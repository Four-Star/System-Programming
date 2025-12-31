/**
 * @author Enoch Jung (github.com/enochjung)
 * @file my_assembler_parsing.c
 * @date 2024-04-15
 * @version 0.1.0
 *
 * @brief 조교가 구현한 SIC/XE 코드 파싱 예시
 */

#include <stdio.h>
#include <stdlib.h>
#include <string.h>

/* 파일명의 "00000000"은 자신의 학번으로 변경할 것 */
#include "my_assembler_20201466.h"

#define MAX_COMMENT_SIZE 100

#define ERR_FILE_IO_FAIL -100
#define ERR_ALLOCATION_FAIL -200
#define ERR_ARRAY_OVERFLOW -1000
#define ERR_ILLEGAL_OPERATOR -10200
#define ERR_ILLEGAL_OPERAND_FORMAT -10300

static int add_inst_to_table(inst *inst_table[], int *inst_table_length,
                             const char *buffer);
static int token_operand_parsing(const char *operand_input,
                                 int operand_input_length, char *operand[]);
static int write_opcode_output(FILE *fp, const token *tok,
                               const inst *inst_table[], int inst_table_length);
// gpt의 도움을 받아 2진수를 16진수의 문자열로 바꾸는 함수
static char binaryToHex(char* binary);
// gpt의 도움을 받아 16진수를 2진수의 문자열로 바꾸는 함수
static char* hexToBinary(char hex_digit);

/**
 * @brief 사용자로부터 SIC/XE 소스코드를 받아서 object code를 출력한다.
 *
 * @details
 * 사용자로부터 SIC/XE 소스코드를 받아서 object code를 출력한다. 특별한 사유가
 * 없는 한 변경하지 말 것.
 */
int main(int argc, char **argv) {
    /** SIC/XE 머신의 instruction 정보를 저장하는 테이블 */
    inst *inst_table[MAX_INST_TABLE_LENGTH];
    int inst_table_length;

    /** SIC/XE 소스코드를 저장하는 테이블 */
    char *input[MAX_INPUT_LINES];
    int input_length;

    /** 소스코드의 각 라인을 토큰 전환하여 저장하는 테이블 */
    token *tokens[MAX_INPUT_LINES];
    int tokens_length;

    /** 소스코드 내의 심볼을 저장하는 테이블 */
    symbol *symbol_table[MAX_TABLE_LENGTH];
    int symbol_table_length;

    /** 소스코드 내의 리터럴을 저장하는 테이블 */
    literal *literal_table[MAX_TABLE_LENGTH];
    int literal_table_length;

    /** 오브젝트 코드를 저장하는 변수 */
    object_code *obj_code = (object_code *)malloc(sizeof(object_code));

    int err = 0;

    if ((err = init_inst_table(inst_table, &inst_table_length,
                               "inst_table.txt")) < 0) {
        fprintf(stderr,
                "init_inst_table: 기계어 목록 초기화에 실패했습니다. "
                "(error_code: %d)\n",
                err);
        return -1;
    }

    if ((err = init_input(input, &input_length, "input.txt")) < 0) {
        fprintf(stderr,
                "init_input: 소스코드 입력에 실패했습니다. (error_code: %d)\n",
                err);
        return -1;
    }

    if ((err = assem_pass1((const inst **)inst_table, inst_table_length,
                           (const char **)input, input_length, tokens,
                           &tokens_length, symbol_table, &symbol_table_length,
                           literal_table, &literal_table_length)) < 0) {
        fprintf(stderr,
                "assem_pass1: 패스1 과정에서 실패했습니다. (error_code: %d)\n",
                err);
        return -1;
    }

//    이번 과제 불필요
//    if ((err = make_opcode_output("output.txt", (const token **)tokens, tokens_length,
//                                  (const inst **)inst_table,
//                                  inst_table_length)) < 0) {
//        fprintf(stderr,
//                "make_opcode_output: opcode 파일 출력 과정에서 실패했습니다. "
//                "(error_code: %d)\n",
//                err);
//        return -1;
//    }

    if ((err = make_symbol_table_output("output_symtab.txt",
                                        (const symbol **)symbol_table,
                                        symbol_table_length)) < 0) {
        fprintf(stderr,
                "make_symbol_table_output: 심볼테이블 파일 출력 과정에서 "
                "실패했습니다. (error_code: %d)\n",
                err);
        return -1;
    }

    if ((err = make_literal_table_output("output_littab.txt",
                                         (const literal **)literal_table,
                                         literal_table_length)) < 0) {
        fprintf(stderr,
                "make_literal_table_output: 리터럴테이블 파일 출력 과정에서 "
                "실패했습니다. (error_code: %d)\n",
                err);
        return -1;
    }

    if ((err = assem_pass2((const token **)tokens, tokens_length,
                           (const inst **)inst_table, inst_table_length,
                           (const symbol **)symbol_table, symbol_table_length,
                           (const literal **)literal_table,
                           literal_table_length, obj_code)) < 0) {
        fprintf(stderr,
                "assem_pass2: 패스2 과정에서 실패했습니다. (error_code: %d)\n",
                err);
        return -1;
    }

    if ((err = make_objectcode_output("output_objectcode.txt",
                                      (const object_code *)obj_code)) < 0) {
        fprintf(stderr,
                "make_objectcode_output: 오브젝트코드 파일 출력 과정에서 "
                "실패했습니다. (error_code: %d)\n",
                err);
        return -1;
    }
    /** 메모리 해제따위 */

    return 0;
}

/**
 * @brief 기계어 목록 파일(inst_table.txt)을 읽어 기계어 목록
 * 테이블(inst_table)을 생성한다.
 *
 * @param inst_table 기계어 목록 테이블의 시작 주소
 * @param inst_table_length 기계어 목록 테이블의 길이를 저장하는 변수 주소
 * @param inst_table_dir 기계어 목록 파일 경로
 * @return 오류 코드 (정상 종료 = 0)
 *
 * @details
 * 기계어 목록 파일(inst_table.txt)을 읽어 기계어 목록 테이블(inst_table)을
 * 생성한다. 기계어 목록 파일 형식은 자유롭게 구현한다. 예시는 다음과 같다.
 *    ==============================================================
 *           | 이름 | 형식 | 기계어 코드 | 오퍼랜드의 갯수 | \n |
 *    ==============================================================
 */
int init_inst_table(inst *inst_table[], int *inst_table_length,
                    const char *inst_table_dir) {
    /** 전 귀찮아서 지시어도 inst_table.txt에 때려박았습니다 */
    FILE *fp;
    int err;

    char buffer[20];

    if ((fp = fopen(inst_table_dir, "r")) == NULL) return ERR_FILE_IO_FAIL;

    while (!feof(fp)) {
        fgets(buffer, 20, fp);
        err = add_inst_to_table(inst_table, inst_table_length, buffer);
        if (err != 0) {
            fclose(fp);
            return err;
        }
    }

    if (fclose(fp) != 0) return ERR_FILE_IO_FAIL;
    err = 0;

    return 0;
}

/**
 * @brief inst_table.txt의 라인 하나를 입력으로 받아, 해당하는 instruction
 * 정보를 inst_table에 저장함.
 */
static int add_inst_to_table(inst *inst_table[], int *inst_table_length,
                             const char *buffer) {
    char name[10];
    char ops[10];
    int format;
    char op[10];

    if (*inst_table_length == MAX_INST_TABLE_LENGTH) return ERR_ARRAY_OVERFLOW;

    sscanf(buffer, "%s %s %d %s\n", name, ops, &format, op);

    if ((inst_table[*inst_table_length] = (inst *)malloc(sizeof(inst))) == NULL)
        return ERR_ALLOCATION_FAIL;

    memcpy(inst_table[*inst_table_length]->str, name, 9);
    inst_table[*inst_table_length]->str[9] = '\0';

    /** !제 마음대로 저장했습니다. 여기선 ops가 operand 개수가 아닙니다! */
    if (ops[0] == '-')
        inst_table[*inst_table_length]->ops = 0;
    else if (ops[0] == 'M')
        inst_table[*inst_table_length]->ops = 1;
    else if (ops[0] == 'N')
        inst_table[*inst_table_length]->ops = 3;
    else if (ops[1] == 'R')
        inst_table[*inst_table_length]->ops = 4;
    else if (ops[1] == 'N')
        inst_table[*inst_table_length]->ops = 5;
    else
        inst_table[*inst_table_length]->ops = 2;

    inst_table[*inst_table_length]->format = format;

    inst_table[*inst_table_length]->op = (char)strtol(op, NULL, 16);

    ++(*inst_table_length);

    return 0;
}

/**
 * @brief SIC/XE 소스코드 파일(input.txt)을 읽어 소스코드 테이블(input)을
 * 생성한다.
 *
 * @param input 소스코드 테이블의 시작 주소
 * @param input_length 소스코드 테이블의 길이를 저장하는 변수 주소
 * @param input_dir 소스코드 파일 경로
 * @return 오류 코드 (정상 종료 = 0)
 */
int init_input(char *input[], int *input_length, const char *input_dir) {
    FILE *fp;

    char buffer[250];
    int length;

    if ((fp = fopen(input_dir, "r")) == NULL) return ERR_FILE_IO_FAIL;

    while (!feof(fp)) {
        if (fgets(buffer, 249, fp) == NULL) break;
        buffer[249] = '\0';
        length = (int)strlen(buffer);
        if ((input[*input_length] = (char *)malloc(length + 1)) == NULL) {
            fclose(fp);
            return ERR_ALLOCATION_FAIL;
        }
        sscanf(buffer, "%[^\r^\n]", input[*input_length]);

        ++(*input_length);
    }

    if (fclose(fp) != 0) return ERR_FILE_IO_FAIL;

    return 0;
}

/**
 * @brief 어셈블리 코드을 위한 패스 1 과정을 수행한다.
 *
 * @param inst_table 기계어 목록 테이블의 주소
 * @param inst_table_length 기계어 목록 테이블의 길이
 * @param input 소스코드 테이블의 주소
 * @param input_length 소스코드 테이블의 길이
 * @param tokens 토큰 테이블의 시작 주소
 * @param tokens_length 토큰 테이블의 길이를 저장하는 변수 주소
 * @param symbol_table 심볼 테이블의 시작 주소
 * @param symbol_table_length 심볼 테이블의 길이를 저장하는 변수 주소
 * @param literal_table 리터럴 테이블의 시작 주소
 * @param literal_table_length 리터럴 테이블의 길이를 저장하는 변수 주소
 * @return 오류 코드 (정상 종료 = 0)
 *
 * @details
 * 어셈블리 코드를 위한 패스1 과정을 수행하는 함수이다. 패스 1에서는 프로그램
 * 소스를 스캔하여 해당하는 토큰 단위로 분리하여 프로그램 라인별 토큰 테이블을
 * 생성한다. 토큰 테이블은 token_parsing 함수를 호출하여 설정하여야 한다. 또한,
 * assem_pass2 과정에서 사용하기 위한 심볼 테이블 및 리터럴 테이블을 생성한다.
 */
int assem_pass1(const inst *inst_table[], int inst_table_length,
                const char *input[], int input_length, token *tokens[],
                int *tokens_length, symbol *symbol_table[],
                int *symbol_table_length, literal *literal_table[],
                int *literal_table_length) {
    int err, address = 0x0;
    int add_address=0x0;
    int literal_count = 0, index=0, byte=-1, decimal;
    char operand_name[10], literal_storage[10], operator_name[10], checkaddr_operator[10], add_operand[10], program_name[10], x_operand[10];

    (*literal_table_length)=0;
    (*symbol_table_length)=0;
    int symbol_t_length=0, literal_t_length=0;

    for (int i = 0; i < input_length; ++i) {
        if ((tokens[i] = (token *)malloc(sizeof(token))) == NULL)
            return ERR_ALLOCATION_FAIL;
        if ((err = token_parsing(input[i], tokens[i], inst_table,
                                 inst_table_length)) != 0)
            return err;

        if (tokens[i]->operand[1] != NULL) {
            strcpy(x_operand, tokens[i]->operand[1]);
        }

        // start나 csect을 만나면 주소 초기화, 프로그램 이름 저장
        if (tokens[i]->operator != NULL) {
            strcpy(checkaddr_operator, tokens[i]->operator);
        }
        if (strcmp(checkaddr_operator, "START")==0 || strcmp(checkaddr_operator, "CSECT")==0) {
            address = 0x0;
            if (tokens[i]->label != NULL) {
                strcpy(program_name, tokens[i]->label);
            }
        }

        // symbol이 있다면 symbol 테이블에 추가
        if (tokens[i]->label != NULL) {
            if ((symbol_table[symbol_t_length] = (symbol *)malloc(sizeof(symbol))) == NULL) {
                return ERR_ALLOCATION_FAIL;
            }
            strcpy(symbol_table[symbol_t_length]->name, tokens[i]->label);
//            printf("%X\n", address);
            symbol_table[symbol_t_length]->addr = address;

            strcpy(symbol_table[symbol_t_length]->Program_Name, program_name);
            (*symbol_table_length) = symbol_t_length;
            symbol_t_length++;

//            if (symbol_table[symbol_t_length-1]->addr != NULL)
//                printf("%X\n", symbol_table[symbol_t_length-1]->addr);
        }

        // 널이 아니라면 간이 버퍼에 operand 저장
        if (tokens[i]->operand[0] != NULL) {
            strcpy(operand_name, tokens[i]->operand[0]);
        }
//        printf("%c\n", tokens[i]->operand[0][0]);
        // 리터럴이 있다면 리터럴 테이블에 추가
        if (tokens[i]->operand[0] != NULL && operand_name[0] == '=') {
            literal_count++;
            strcpy(literal_storage, operand_name);
        }

        if (tokens[i]->operator != NULL) {
            strcpy(operator_name, tokens[i]->operator);
//            printf("%s\n", operator_name);
        }
        if (strcmp(operator_name, "LTORG")==0 || (strcmp(operator_name, "CSECT")==0 && literal_count>0) || (strcmp(operator_name, "END")==0 && literal_count>0)) {
            if ((literal_table[literal_t_length] = (literal *)malloc(sizeof(literal))) == NULL) {
                return ERR_ALLOCATION_FAIL;
            }
            strcpy(literal_table[literal_t_length]->literal, literal_storage);
            literal_table[literal_t_length]->addr = address;

            char *literal_byte = strtok(literal_storage, "'");
            literal_byte = strtok(literal_byte, "'");


            address = address + add_address;
            (*literal_table_length) = literal_t_length;
            literal_t_length++;
            literal_count=0;
        }


//        // operator가 inst_table에 있는지 확인
        if ((index = search_opcode(checkaddr_operator, inst_table, inst_table_length)) >= 0) {
            byte = inst_table[index]->format;
            if (byte == 0) {
                add_address = 0x0;
                // 바이트는 1더하기
                if (strcmp(checkaddr_operator, "BYTE") == 0) {
                    add_address = 0x1;
                }
                    // 워드는 3더하기
                else if (strcmp(checkaddr_operator, "WORD") == 0) {
                    add_address = 0x3;
                }
                    //resb는 뒤에 있는 숫자를 변환하여 더하기
                else if (strcmp(checkaddr_operator, "RESB") == 0) {
                    if (tokens[i]->operand[0] != NULL) {
                        strcpy(add_operand, tokens[i]->operand[0]);
                    }
                    add_address = strtol(add_operand, NULL, 10);
                }
                    //resw는 뒤에 있는 숫자 변환하고 *3 이후에 더하기
                else if (strcmp(checkaddr_operator, "RESW") == 0) {
                    if (tokens[i]->operand[0] != NULL) {
                        strcpy(add_operand, tokens[i]->operand[0]);
                    }
                    add_address = strtol(add_operand, NULL, 10);
                    add_address = add_address * 3;
                }
                    // equ일때는 뒤에 들어오는 게 * 이면 주소값 을 저장하고
                    // 수식이 있을 때는 계산 값을 더한다.
                else if (strcmp(checkaddr_operator, "EQU") == 0) {
                    if (tokens[i]->operand[0] != NULL) {
                        strcpy(add_operand, tokens[i]->operand[0]);
                    }
                    // *이 들어오면 기존의 주소를 저장
                    if (add_operand[0] == '*') {
                        symbol_table[symbol_t_length-1]->addr = address;
                    }
                    else {
                        char *op2;
                        char *op1 = strtok_r(add_operand, "-", &op2);
                        // 첫번째 인자 주소 찾기
                        for (int j=0; j<symbol_t_length; j++) {
                            if (strcmp(op1, symbol_table[j]->name) == 0) {
                                add_address = symbol_table[j]->addr;
                            }
                        }
                        //두번째 인자 주소찾기
                        for (int j=0; j<symbol_t_length; j++) {
                            if (strcmp(op2, symbol_table[j]->name) == 0) {
                                address = add_address - symbol_table[j]->addr;
                            }
                        }
                        symbol_table[symbol_t_length-1]->addr = address;
                    }
                }
            }
            else if (byte == 1) {
                add_address = 0x1;
                tokens[i]->nixbpe = '0';
            }
            else if (byte == 2) {
                add_address = 0x2;
                tokens[i]->nixbpe = '0';
            }
            else if (byte == 3) {
                add_address = 0x3;
                tokens[i]->nixbpe = '1';
                if (checkaddr_operator[0] == '+') {
                    add_address = 0x4;
                    tokens[i]->nixbpe = 'e';
                }
                else if (operand_name[0] == '@') {
                    tokens[i]->nixbpe = 'n';
                }
                else if (operand_name[0] == '#') {
                    tokens[i]->nixbpe = 'i';
                }
                else if (x_operand[0] == 'X') {
                    tokens[i]->nixbpe = 'x';
                }
            }
            // 각 포맷에 대하여 주소를 더한다.
            address = address + add_address;
        }
//        printf("%X\n", address);
    }

    *tokens_length = input_length;

    return 0;
}

/**
 * @brief 한 줄의 소스코드를 파싱하여 토큰에 저장한다.
 *
 * @param input 파싱할 소스코드 문자열
 * @param tok 결과를 저장할 토큰 구조체 주소
 * @param inst_table 기계어 목록 테이블의 주소
 * @param inst_table_length 기계어 목록 테이블의 길이
 * @return 오류 코드 (정상 종료 = 0)
 */
#define PARSE_WITHOUT_SCANF
int token_parsing(const char *input, token *tok, const inst *inst_table[],
                  int inst_table_length) {
    int input_length = strlen(input);

    tok->label = NULL;
    tok->operator= NULL;
    tok->operand[0] = NULL;
    tok->operand[1] = NULL;
    tok->operand[2] = NULL;
    tok->comment = NULL;

    if (input[0] == '.') {
        if ((tok->comment = (char *)malloc(input_length)) == NULL)
            return ERR_ALLOCATION_FAIL;
        sscanf(input + 1, " %[^\0]", tok->comment);
        tok->comment[input_length] = '\0';
    } else {
#ifdef PARSE_WITHOUT_SCANF
        /** 이렇게 루프 돌면서 직접 파싱하는 걸 권장합니다 */
        int token_cnt = 0;
        for (int st = 0; st < input_length && token_cnt < 3; ++st) {
            int end = st;
            for (; input[end] != '\t' && input[end] != '\0'; ++end)
                ;

            switch (token_cnt) {
                case 0:
                    if (st < end) {
                        if ((tok->label = (char *)malloc(end - st + 1)) == NULL)
                            return ERR_ALLOCATION_FAIL;
                        memcpy(tok->label, input + st, end - st);
                        tok->label[end - st] = '\0';
                    }
                    break;

                case 1:
                    if (st < end) {
                        if ((tok->operator=(char *) malloc(end - st + 1)) ==
                            NULL)
                            return ERR_ALLOCATION_FAIL;
                        memcpy(tok->operator, input + st, end - st);
                        tok->operator[end - st] = '\0';
                    }
                    break;

                case 2:
                    if (st < end) {
                        int err;
                        if ((err = token_operand_parsing(input + st, end - st,
                                                         tok->operand)) != 0)
                            return err;
                    }

                    st = end + 1;
                    end = input_length;
                    if (st < end) {
                        if ((tok->comment = (char *)malloc(end - st + 1)) ==
                            NULL)
                            return ERR_ALLOCATION_FAIL;
                        memcpy(tok->comment, input + st, end - st);
                        tok->comment[end - st] = '\0';
                    }
            }

            ++token_cnt;
            st = end;
        }
#else
        /** 전 귀찮아서 scanf로 했었습니다 */
        char label[100] = {};
        char opr[100] = {};
        char opd[100] = {};
        char comment[100] = {};

        const char *str = input;

        int n = 0;
        sscanf(str, "%[^\t]%n", label, &n);
        str += (str[n] != '\0' ? n + 1 : n);
        n = 0;
        sscanf(str, "%[^\t]%n", opr, &n);
        str += (str[n] != '\0' ? n + 1 : n);
        n = 0;
        sscanf(str, "%[^\t]%n", opd, &n);
        str += (str[n] != '\0' ? n + 1 : n);
        sscanf(str, "%[^\0]", comment);

        if (label[0] != '\0') {
            int len = strlen(label);
            tok->label = (char *)malloc(len + 1);
            memcpy(tok->label, label, len + 1);
        }
        if (opr[0] != '\0') {
            int len = strlen(opr);
            tok->operator=(char *) malloc(len + 1);
            memcpy(tok->operator, opr, len + 1);
        }
        if (opd[0] != '\0') {
            int len = strlen(opd);
            token_operand_parsing(opd, len, tok->operand);
        }
        if (comment[0] != '\0') {
            int len = strlen(comment);
            tok->comment = (char *)malloc(len + 1);
            memcpy(tok->comment, comment, len + 1);
        }
#endif
    }

    return 0;
}

/**
 * @brief 피연산자 문자열을 파싱하여 operand에 저장함. 문자열은 \0으로 끝나지
 * 않을 수 있기에, operand_input_length로 문자열의 길이를 전달해야 함.
 */
static int token_operand_parsing(const char *operand_input,
                                 int operand_input_length, char *operand[]) {
#ifdef PARSE_WITHOUT_SCANF
    /** 직접 구현해보니 많이 귀찮네요 */
    int operand_cnt = 0;
    for (int st = 0; st < operand_input_length; ++st) {
        int end = st;

        for (; operand_input[end] != ',' && operand_input[end] != '\t' &&
               operand_input[end] != '\0';
               ++end)
            ;

        switch (operand_cnt) {
            case 0:
                if ((operand[0] = (char *)malloc(end - st + 1)) == NULL)
                    return ERR_ALLOCATION_FAIL;
                memcpy(operand[0], operand_input + st, end - st);
                operand[0][end - st] = '\0';
                break;

            case 1:
                if ((operand[1] = (char *)malloc(end - st + 1)) == NULL)
                    return ERR_ALLOCATION_FAIL;
                memcpy(operand[1], operand_input + st, end - st);
                operand[1][end - st] = '\0';
                break;

            case 2:
                if ((operand[2] = (char *)malloc(end - st + 1)) == NULL)
                    return ERR_ALLOCATION_FAIL;
                memcpy(operand[2], operand_input + st, end - st);
                operand[2][end - st] = '\0';
                if (end != operand_input_length)
                    return ERR_ILLEGAL_OPERAND_FORMAT;
                break;
        }

        ++operand_cnt;
        st = end;
    }
#else
    /** 대충 파싱 */
    char o0[100] = {};
    char o1[100] = {};
    char o2[100] = {};

    const char *str = operand_input;

    int n = 0;
    sscanf(str, "%[^,]%n", o0, &n);
    str += (str[n] != '\0' ? n + 1 : n);
    n = 0;
    sscanf(str, "%[^,]%n", o1, &n);
    str += (str[n] != '\0' ? n + 1 : n);
    sscanf(str, "%[^\0]", o2);

    if (o0[0] != '\0') {
        int len = strlen(o0);
        operand[0] = (char *)malloc(len + 1);
        memcpy(operand[0], o0, len + 1);
    }
    if (o1[0] != '\0') {
        int len = strlen(o1);
        operand[1] = (char *)malloc(len + 1);
        memcpy(operand[1], o1, len + 1);
    }
    if (o2[0] != '\0') {
        int len = strlen(o2);
        operand[2] = (char *)malloc(len + 1);
        memcpy(operand[2], o2, len + 1);
    }
#endif

    return 0;
}

/**
 * @brief 기계어 목록 테이블에서 특정 기계어를 검색하여, 해당 기계에가 위치한
 * 인덱스를 반환한다.
 *
 * @param str 검색할 기계어 문자열
 * @param inst_table 기계어 목록 테이블 주소
 * @param inst_table_length 기계어 목록 테이블의 길이
 * @return 기계어의 인덱스 (해당 기계어가 없는 경우 -1)
 *
 * @details
 * 기계어 목록 테이블에서 특정 기계어를 검색하여, 해당 기계에가 위치한 인덱스를
 * 반환한다. '+JSUB'와 같은 문자열에 대한 처리는 자유롭게 처리한다.
 */
int search_opcode(const char *str, const inst *inst_table[],
                  int inst_table_length) {
    /** 함수명을 search_instruction으로 정했어야 했는데... 강을 많이 건넜네요 */
    if (str[0] == '+')
        return search_opcode(str + 1, inst_table, inst_table_length);

    for (int i = 0; i < inst_table_length; ++i) {
        if (strcmp(str, inst_table[i]->str) == 0) return i;
    }

    return -1;
}

/**
 * @brief 소스코드 명령어 앞에 OPCODE가 기록된 코드를 파일에 출력한다.
 * `output_dir`이 NULL인 경우 결과를 stdout으로 출력한다. 프로젝트 1에서는
 * 불필요하다.
 *
 * @param output_dir 코드를 저장할 파일 경로, 혹은 NULL
 * @param tokens 토큰 테이블 주소
 * @param tokens_length 토큰 테이블의 길이
 * @param inst_table 기계어 목록 테이블 주소
 * @param inst_table_length 기계어 목록 테이블의 길이
 * @return 오류 코드 (정상 종료 = 0)
 *
 * @details
 * 소스코드 명령어 앞에 OPCODE가 기록된 코드를 파일에 출력한다. `output_dir`이
 * NULL인 경우 결과를 stdout으로 출력한다. 명세서에 주어진 출력 예시와 완전히
 * 동일할 필요는 없다. 프로젝트 1에서는 불필요하다.
 */
int make_opcode_output(const char *output_dir, const token *tokens[],
                       int tokens_length, const inst *inst_table[],
                       int inst_table_length) {
    FILE *fp;
    int err = 0;

    if (output_dir == NULL)
        fp = stdout;
    else if ((fp = fopen(output_dir, "w")) == NULL)
        return ERR_FILE_IO_FAIL;

    for (int i = 0; i < tokens_length; ++i) {
        if ((err = write_opcode_output(fp, tokens[i], inst_table,
                                       inst_table_length)) != 0) {
            break;
        }
    }

    if (fp != stdout) {
        if (fclose(fp) != 0) return ERR_FILE_IO_FAIL;
    }

    return 0;
}

/**
 * @brief 토큰 하나에 담긴 정보를 fp에 출력함.
 */
static int write_opcode_output(FILE *fp, const token *tok,
                               const inst *inst_table[],
                               int inst_table_length) {
    if (tok->label == NULL && tok->operator== NULL) {
        fprintf(fp, ".\t%s\n", tok->comment == NULL ? "" : tok->comment);
        return 0;
    }

    fprintf(fp, "%-8s%-8s", (tok->label != NULL?tok->label : ""), (tok->operator != NULL?tok->operator:""));

    char buffer[50] = {};
    if (tok->operand[2] != NULL)
        sprintf(buffer, "%s,%s,%s", tok->operand[0], tok->operand[1],
                tok->operand[2]);
    else if (tok->operand[1] != NULL)
        sprintf(buffer, "%s,%s", tok->operand[0], tok->operand[1]);
    else if (tok->operand[0] != NULL)
        sprintf(buffer, "%s", tok->operand[0]);

    fprintf(fp, "%-26s", buffer);

    if (tok->operator!= NULL) {
        int inst_idx =
                search_opcode(tok->operator, inst_table, inst_table_length);
        if (inst_idx < 0) return ERR_ILLEGAL_OPERATOR;

        if (inst_table[inst_idx]->format > 0) {
            unsigned char op = inst_table[inst_idx]->op;
            fprintf(fp, "%02X", op);
        } else
            fprintf(fp, "  ");
    }

    fprintf(fp, "    %s\n", tok->comment != NULL ? tok->comment : "");

    return 0;
}

/**
 * @brief 어셈블리 코드을 위한 패스 2 과정을 수행한다.
 *
 * @param tokens 토큰 테이블 주소
 * @param tokens_length 토큰 테이블 길이
 * @param inst_table 기계어 목록 테이블 주소
 * @param inst_table_length 기계어 목록 테이블 길이
 * @param symbol_table 심볼 테이블 주소
 * @param symbol_table_length 심볼 테이블 길이
 * @param literal_table 리터럴 테이블 주소
 * @param literal_table_length 리터럴 테이블 길이
 * @param obj_code 오브젝트 코드에 대한 정보를 저장하는 구조체 주소
 * @return 오류 코드 (정상 종료 = 0)
 *
 * @details
 * 어셈블리 코드를 기계어 코드로 바꾸기 위한 패스2 과정을 수행한다. 패스 2의
 * 프로그램을 기계어로 바꾸는 작업은 라인 단위로 수행된다.
 */
int assem_pass2(const token *tokens[], int tokens_length,
                const inst *inst_table[], int inst_table_length,
                const symbol *symbol_table[], int symbol_table_length,
                const literal *literal_table[], int literal_table_length,
                object_code *obj_code) {
    /* add your code */
    int index=-1;
    int PC=0x0, op_address=0x0, add_address=0x0;          // pc주소 실제주소
    // 각각의 레지스터 번호
    char X[5]="0001", A[5]="0000" , S[5]="0100" , T[5]="0101";
    char OP_CODE[9], nixbpe[7], address[21], add_operand[10];
    char *object;
    char operator_loop[10], literal_storage[10], binary[30];
    int format=-1, object_index=0, program_name_index=0, extdef_index=0, extref_index=0,extdeflength_index=0,extreflength_index=0;
    // 라인 하나씩 순회
    for (int i=0; i<tokens_length; i++) {
        // 버퍼들 초기화
        format=-1;
        memset(OP_CODE, '\0', sizeof(OP_CODE));
        memset(nixbpe, '\0', sizeof(nixbpe));
        memset(address, '\0', sizeof(address));
        memset(literal_storage, '\0', sizeof(literal_storage));

        // operator가 inst목록에 있는지 확인, opcode추출, PC구하기,
        // 일단 operator 추출
        if (tokens[i]->operator != NULL) {
            strcpy(operator_loop, tokens[i]->operator);
        }
        // INST 테이블에서 위치한거 확인
        if ((index = search_opcode(operator_loop, inst_table, inst_table_length)) >= 0) {
            // unsigned char를 문자열로 결국 바꿔야함
            sprintf(OP_CODE, "%02X", inst_table[index]->op);
            format = inst_table[index]->format;
            //printf("%s\n", OP_CODE);
            //op코드 이진화 완료?
        }

        // 지시어일때,
        if (format == 0) {
            char *label;
            add_address = 0x0;
            // 프로그램 시작 때 초기화
            if (strcmp(operator_loop, "START")==0 || strcmp(operator_loop, "CSECT")==0) {
                memset(literal_storage, '\0', sizeof(literal_storage));
                label = tokens[i]->label;
                obj_code->program_name[program_name_index++] = label;
                op_address = 0x0;
                if (tokens[i]->label != NULL) {
                    strcpy(operator_loop, tokens[i]->label);
                }
            }

            // ltorg를 만났을 때는 리터럴 테이블 참조
            // 여기서 op코드가 있음
            if (literal_storage[0]!='\0' && ((strcmp(operator_loop, "LTORG") == 0) || (strcmp(operator_loop, "CESET") == 0) || (strcmp(operator_loop, "END") == 0))) {
                for (int j=0; j<literal_table_length+1; j++) {
                    if (strcmp(literal_storage, literal_table[j]->literal) == 0) {
                        op_address = literal_table[j]->addr;
                        strcpy(address, literal_table[j]->literal);
                        break;
                    }
                }
                char *op1;
                char *op2;
                char *op3;
                op1 = strtok_r(address, "'", &op2);
                op2 = strtok_r(op2, "'", &op3);

                if (strcmp(op1, "C") == 0) {
                    sprintf(address, "%02X%02X%02X", op2[0], op2[1], op2[2]);
                }
                else {
                    strcpy(address, op2);
                }

                continue;
            }

            //여기서도 기계어가 반환됨
            else if (strcmp(operator_loop, "BYTE") == 0) {
                add_address = 0x1;
                char str[20];
                if (tokens[i]->operand[0] != NULL) {
                    strcpy(str, tokens[i]->operand[0]);
                }

                // GPT 코드입니다.
                char extracted[3]; // 추출된 문자열을 저장할 배열
                char *start, *end; // ' 문자의 시작과 끝 위치를 저장할 포인터

                // ' 문자의 시작 위치를 찾음
                start = strchr(str, '\'');
                if (start == NULL) {
                    printf("Invalid input format\n");
                    return 1;
                }

                // ' 문자의 끝 위치를 찾음
                end = strchr(start + 1, '\'');
                if (end == NULL) {
                    return 1;
                }

                // 시작 위치부터 끝 위치까지의 문자열을 추출하여 새로운 배열에 복사
                strncpy(extracted, start + 1, end - start - 1);
                extracted[end - start - 1] = '\0';

                object = extracted;
                obj_code->object_code[object_index++] = object;
                printf("%s\n", obj_code->object_code[object_index-1]);
            }
            // 여기서는 BUFEND-BUFFER밖에 없는데
            else if (strcmp(operator_loop, "WORD") == 0) {
                add_address = 0x3;
                char operand_word[20];
                if (tokens[i]->operand[0] != NULL) {
                    strcpy(operand_word, tokens[i]->operand[0]);
                }
                char *op1;
                char *op2;
                int front=0x0, back=0x0;
                op1 = strtok_r(operand_word, "-", &op2);

                for (int k=0; k<symbol_table_length+1; k++) {
                    if (strcmp(op1, symbol_table[k]->name)==0
                        && strcmp(obj_code->program_name[program_name_index-1], symbol_table[k]->Program_Name)==0) {
                        front = symbol_table[k]->addr;
                    }
                    if (strcmp(op2, symbol_table[k]->name)==0
                        && strcmp(obj_code->program_name[program_name_index-1], symbol_table[k]->Program_Name)==0) {
                        front = symbol_table[k]->addr;
                    }
                }
                front == front-back;
                sprintf(OP_CODE, "%06d", front);
                object = OP_CODE;
                obj_code->object_code[object_index++] = object;
                printf("%s\n", obj_code->object_code[object_index-1]);
            }

            // 얜 주소에만 관련된애
            else if (strcmp(operator_loop, "RESB") == 0) {
                if (tokens[i]->operand[0] != NULL) {
                    strcpy(add_operand, tokens[i]->operand[0]);
                }
                add_address = strtol(add_operand, NULL, 10);
            }
            else if (strcmp(operator_loop, "RESW") == 0) {
                if (tokens[i]->operand[0] != NULL) {
                    strcpy(operator_loop, tokens[i]->operand[0]);
                }
                add_address = strtol(add_operand, NULL, 10);
                add_address = add_address * 3;
            }
            //얜 상관 없음
            else if (strcmp(operator_loop, "EQU") == 0) {
                continue;
            }
            else if (strcmp(operator_loop, "EXTDEF") == 0) {
//                char *op1;
//                char *op2;
//                char *op3;
//                char operand_exdef[50];
//                int index_def=0;
//                if (tokens[i]->operand[0] != NULL) {
//                    strcpy(operand_exdef, tokens[i]->operand[0]);
//                }
//                else {
//                    continue;
//                }
//                op1 = strtok_r(operand_exdef, ",", &op2);
//                obj_code->extdef[extdef_index++] = op1;
//                index_def++;
//                if (op2 == NULL) {
//                    continue;
//                }
//                op2 = strtok_r(op2, ",", &op3);
//                obj_code->extdef[extdef_index++] = op2;
//                index_def++;
//                if (op3 == NULL) {
//                    continue;
//                }
//                obj_code->extdef[extdef_index++] = op3;
//                index_def++;
//                obj_code->extdef_length[extdeflength_index++] = extdef_index-1;
            }
            else if (strcmp(operator_loop, "EXTREF") == 0) {
                continue;
            }
        }


        // 1형식은 예시에 없으니까
        else if (format == 1) {
            continue;
        }

        // 2형식부터 하자
        else if (format == 2) {
            //레지스터 버퍼
            char register1[5], register2[5];
            char operand_reg[3];
            memset(register1, '\0', sizeof(register1));
            memset(register2, '\0', sizeof(register2));

            // operand[0] 을 register1에 대입
            // x, a, s, t만 있음
            if (tokens[i]->operand[0] != NULL) {
                strcpy(operand_reg, tokens[i]->operand[0]);
                if (operand_reg[0] == 'X') {
                    strcpy(register1, X);
                }
                else if (operand_reg[0] == 'A') {
                    strcpy(register1, A);
                }
                else if (operand_reg[0] == 'S') {
                    strcpy(register1, S);
                }
                else if (operand_reg[0] == 'T') {
                    strcpy(register1, T);
                }
            }
//            printf("%s ", register1);

            // OPERAND[1]이 있을 때
            if (tokens[i]->operand[1] != NULL) {
                strcpy(operand_reg, tokens[i]->operand[1]);
                if (operand_reg[0] == 'X') {
                    strcpy(register2, X);
                }
                else if (operand_reg[0] == 'A') {
                    strcpy(register2, A);
                }
                else if (operand_reg[0] == 'S') {
                    strcpy(register2, S);
                }
                else if (operand_reg[0] == 'T') {
                    strcpy(register2, T);
                }
            }
            // operand[1]이 없을때
            // 두번째 레지스터가 없을 때
            else {
                strcpy(register2, "0000");
            }
//            printf("%s\n", register2);

            char total_r[3];
            total_r[0] = binaryToHex(register1);
            total_r[1] = binaryToHex(register2);
            total_r[2] = '\0';
//            printf("%s\n", total_r);

            strcat(OP_CODE, total_r);
            object = OP_CODE;

            obj_code->object_code[object_index++] = object;
            printf("%s\n", obj_code->object_code[object_index-1]);

            // 주소도 더해야하는데
            add_address = 0x2;
//            obj_code->length[i] = obj_code->length[i-1] + 0x2;
        }



        // 3, 4형식일 때
        else if (format == 3) {
            char operand_nixbpe[10];
            memset(operand_nixbpe, '\0', sizeof(operand_nixbpe));
            // 일단 3형식 4형식 따로
            // 4형식
            if (operator_loop[0] == '+') {
                PC = op_address + 0x4;
                add_address = 0x4;

                // nixbpe 비트는 땄어
                if (tokens[i]->nixbpe == 'e') {
                    strcpy(nixbpe, "110001");
                    if (tokens[i]->operand[1] != NULL) {
                        strcpy(operand_nixbpe, tokens[i]->operand[1]);
                    }
                    // 4형식인데 x가 있어서 루프를 돌아야됨
                    if (operand_nixbpe[0] == 'X') {
                        strcpy(nixbpe, "111001");
                    }
                }
//                printf("%s\n", nixbpe);

                // 그럼 남은 건 주소비트
                strcpy(address, "00000");

                // 그럼 합쳐야됨

                // gpt 코드
                strcpy(binary, hexToBinary(OP_CODE[0]));
                strcpy(binary+4, hexToBinary(OP_CODE[1]));

                binary[strlen(binary)-2] = '\0';

                strcat(binary, nixbpe);
                char hexstring[4], part[5];
                hexstring[3] = '\0';
                for (int k=0; k<3; k++) {
                    strncpy(part, binary+(k*4), 4);
                    part[4]='\0';
                    hexstring[k] = binaryToHex(part);
                }
                strcpy(binary, hexstring);

                strcat(binary, address);
                object = binary;
                obj_code->object_code[object_index++] = object;
                printf("%s\n", obj_code->object_code[object_index-1]);
            }
            // 3형식
            else {
                PC = op_address + 0x3;
                add_address = 0x3;
                char operand_3[20];
                memset(operand_3, '\0', sizeof(operand_3));
                // 심볼 테이블에 있는지 확인하고 이를 (주소 - pc)하면 되지?

                // nixbpe 의 기본
                strcpy(nixbpe, "110010");
                if (tokens[i]->operand[0] != NULL) {
                    strcpy(operand_3, tokens[i]->operand[0]);
                }
                //rsub의 경우
                else {
                    object = "4F0000";
                    obj_code->object_code[object_index++] = object;
                    printf("%s\n", obj_code->object_code[object_index-1]);
                    continue;
                }

                // immediate
                if (operand_3[0] == '#') {
                    strcpy(nixbpe, "010000");
                    memmove(operand_3, operand_3+1, strlen(operand_3));
                    sprintf(address, "%03X", atoi(operand_3));
//                    printf("%s\n", address);
                }

                // 리터럴을 사용할 때
                else if (operand_3[0] == '=') {
                    strcpy(literal_storage, operand_3);
                    int addr;
                    for (int k=0; k<literal_table_length+1; k++) {
                        if (strcmp(operand_3, literal_table[k]->literal) == 0) {
                            addr = literal_table[k]->addr - PC;
                        }
                    }
                    sprintf(address, "%03X", addr);
//                    printf("%s\n", address);
                }

                // indirect
                else if (operand_3[0] == '@') {
                    int buf;
                    strcpy(nixbpe, "100010");
                    memmove(operand_3, operand_3+1, strlen(operand_3));
//                    printf("%s\n", operand_3);
                    for (int j=0; j<symbol_table_length+1; j++) {
                        // 심볼테이블에 존재하고 프로그램 이름도 같을 때
                        if ((strcmp(operand_3, symbol_table[j]->name)==0) &&
                            strcmp(obj_code->program_name[program_name_index-1], symbol_table[j]->Program_Name)==0) {
                            buf = symbol_table[j]->addr - PC;
//                            printf("%d\n", buf);
                        }
                        else {
                            strcpy(address, "000");
                        }
                    }
                    sprintf(address, "%03X", buf);
                }
                else {
                    int buf;
                    for (int j=0; j<symbol_table_length+1; j++) {
                        // 심볼테이블에 존재하고 프로그램 이름도 같을 때
                        if ((strcmp(operand_3, symbol_table[j]->name)==0) &&
                            strcmp(obj_code->program_name[program_name_index-1], symbol_table[j]->Program_Name)==0) {
                            buf = symbol_table[j]->addr - PC;
//                            printf("%X\n", buf);
                        }
                        else {
                            strcpy(address, "000");
                        }
                    }
                    if (buf >= 0) {
                        sprintf(address, "%03X", buf);
                    }
                    else {
                        sprintf(address, "%03X", buf);
                        strcpy(address, address+5);
                    }
//                    printf("%s\n", address);
                }

                // gpt 코드
                strcpy(binary, hexToBinary(OP_CODE[0]));
                strcpy(binary+4, hexToBinary(OP_CODE[1]));

                binary[strlen(binary)-2] = '\0';

                strcat(binary, nixbpe);
                char hexstring[4], part[5];
                hexstring[3] = '\0';
                for (int k=0; k<3; k++) {
                    strncpy(part, binary+(k*4), 4);
                    part[4]='\0';
                    hexstring[k] = binaryToHex(part);
                }
                strcpy(binary, hexstring);

                strcat(binary, address);
                object = binary;
                obj_code->object_code[object_index++] = object;
                printf("%s\n", obj_code->object_code[object_index-1]);
            }
        }
        // 주소 더하기
        op_address = op_address + add_address;
    }

//    printf("%s\n", obj_code->object_code[9]);
//    for (int p=0; p<100; p++) {
//        if (obj_code->object_code[p] != NULL) {
//            printf("%s\n", obj_code->object_code[p]);
//        }
//        printf("%s\n", obj_code->object_code[p]);
//    }

    return 0;
}

/**
 * @brief 심볼 테이블을 파일로 출력한다. `symbol_table_dir`이 NULL인 경우 결과를
 * stdout으로 출력한다.
 *
 * @param symbol_table_dir 심볼 테이블을 저장할 파일 경로, 혹은 NULL
 * @param symbol_table 심볼 테이블 주소
 * @param symbol_table_length 심볼 테이블 길이
 * @return 오류 코드 (정상 종료 = 0)
 *
 * @details
 * 심볼 테이블을 파일로 출력한다. `symbol_table_dir`이 NULL인 경우 결과를
 * stdout으로 출력한다. 명세서에 주어진 출력 예시와 완전히 동일할 필요는 없다.
 */
int make_symbol_table_output(const char *symbol_table_dir,
                             const symbol *symbol_table[],
                             int symbol_table_length) {
    /* add your code */
    FILE *fp;
    int err = 0;
    char buf[10];

    if (symbol_table_dir == NULL) {
        fp = stdout;
    }
    else if ((fp = fopen(symbol_table_dir, "w")) == NULL) {
        return ERR_FILE_IO_FAIL;
    }

    for (int i=0; i<symbol_table_length+1; i++) {
        fprintf(fp, "%s\t", (symbol_table[i]->name != NULL ? symbol_table[i]->name : ""));
//        if (symbol_table[i]->addr != NULL) {
//            // gpt를 이용한 16진수를 문자열로 변환하는 법
//            printf("%x\n", symbol_table[i]->addr);
//            sprintf(buf, "%X", (symbol_table[i]->addr != NULL ? symbol_table[i]->addr : 0x0));
//        }
//        printf("%x\n", symbol_table[i]->addr);
        sprintf(buf, "%X", (symbol_table[i]->addr != NULL ? symbol_table[i]->addr : 0x0));
        fprintf(fp, "%s\t", buf);
        fprintf(fp, "%s\n", (symbol_table[i]->Program_Name != NULL ? symbol_table[i]->Program_Name : ""));
    }

    return 0;
}

/**
 * @brief 리터럴 테이블을 파일로 출력한다. `literal_table_dir`이 NULL인 경우
 * 결과를 stdout으로 출력한다.
 *
 * @param literal_table_dir 리터럴 테이블을 저장할 파일 경로, 혹은 NULL
 * @param literal_table 리터럴 테이블 주소
 * @param literal_table_length 리터럴 테이블 길이
 * @return 오류 코드 (정상 종료 = 0)
 *
 * @details
 * 리터럴 테이블을 파일로 출력한다. `literal_table_dir`이 NULL인 경우 결과를
 * stdout으로 출력한다. 명세서에 주어진 출력 예시와 완전히 동일할 필요는 없다.
 */
int make_literal_table_output(const char *literal_table_dir,
                              const literal *literal_table[],
                              int literal_table_length) {
    /* add your code */
    FILE *fp;
    int err = 0;
    char buf[10];

    if (literal_table == NULL) {
        fp = stdout;
    }
    else if ((fp = fopen(literal_table_dir, "w")) == NULL) {
        return ERR_FILE_IO_FAIL;
    }

    for (int i=0; i<literal_table_length+1; i++) {
        fprintf(fp, "%s\t", (literal_table[i]->literal != NULL ? literal_table[i]->literal : ""));
        if (literal_table[i]->addr != NULL) {
            // gpt를 이용한 16진수를 문자열로 변환하는 법
            sprintf(buf, "%X", literal_table[i]->addr);
        }
        fprintf(fp, "%s\n", buf);
    }

    return 0;
}

/**
 * @brief 오브젝트 코드를 파일로 출력한다. `objectcode_dir`이 NULL인 경우 결과를
 * stdout으로 출력한다.
 *
 * @param objectcode_dir 오브젝트 코드를 저장할 파일 경로, 혹은 NULL
 * @param obj_code 오브젝트 코드에 대한 정보를 담고 있는 구조체 주소
 * @return 오류 코드 (정상 종료 = 0)
 *
 * @details
 * 오브젝트 코드를 파일로 출력한다. `objectcode_dir`이 NULL인 경우 결과를
 * stdout으로 출력한다. 명세서의 주어진 출력 결과와 완전히 동일해야 한다.
 * 예외적으로 각 라인의 뒤쪽 공백 문자 혹은 개행 문자의 차이는 허용한다.
 */
int make_objectcode_output(const char *objectcode_dir,
                           const object_code *obj_code) {
    /* add your code */
//    printf("%s\n", obj_code->object_code[1]);
//    for (int i=0; i<100; i++) {
//        if (obj_code->object_code[i] == NULL) break;
//        printf("%s\n", obj_code->object_code[i]);
//    }

    return 0;
}

static char binaryToHex(char* binary) {
    if (strcmp(binary, "0000") == 0) return '0';
    if (strcmp(binary, "0001") == 0) return '1';
    if (strcmp(binary, "0010") == 0) return '2';
    if (strcmp(binary, "0011") == 0) return '3';
    if (strcmp(binary, "0100") == 0) return '4';
    if (strcmp(binary, "0101") == 0) return '5';
    if (strcmp(binary, "0110") == 0) return '6';
    if (strcmp(binary, "0111") == 0) return '7';
    if (strcmp(binary, "1000") == 0) return '8';
    if (strcmp(binary, "1001") == 0) return '9';
    if (strcmp(binary, "1010") == 0) return 'A';
    if (strcmp(binary, "1011") == 0) return 'B';
    if (strcmp(binary, "1100") == 0) return 'C';
    if (strcmp(binary, "1101") == 0) return 'D';
    if (strcmp(binary, "1110") == 0) return 'E';
    if (strcmp(binary, "1111") == 0) return 'F';
    return '\0'; // 오류 처리
}

static char* hexToBinary(char hex_digit) {
    switch (hex_digit) {
        case '0': return "0000";
        case '1': return "0001";
        case '2': return "0010";
        case '3': return "0011";
        case '4': return "0100";
        case '5': return "0101";
        case '6': return "0110";
        case '7': return "0111";
        case '8': return "1000";
        case '9': return "1001";
        case 'A': return "1010";
        case 'B': return "1011";
        case 'C': return "1100";
        case 'D': return "1101";
        case 'E': return "1110";
        case 'F': return "1111";
        default: return NULL;
    }
}