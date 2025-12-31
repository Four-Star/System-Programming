import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 * objectcodeloader와 instructionexecutor에서 함수 호출을 받는다.
 * 즉, 이것들을 처리할 자료구조와 함수를 갖는다.
 * objectcodeloader에서는
 * 메모리 할당 받아야 하고 estab도 만들고 modi에 의한 변형도 해야해 이거에 관한 자료구조도 있어야지
 * instructionexecutor에서는
 * opcode에 따라서 레지스터 값이 바뀌겠지, 참조하는 주소도 바뀔테고
 * 독립적인거로는
 * 이건 생각해봐
 */
public class ResourceManager {
    public byte[] memory;
    private static ResourceManager instance;
    /**
     * objeccodeloader와 관련된 변수
     * 시작주소, estab, objectcode, modi에 관련한 부분을 저장할 자료구조
     */
    private int startaddress;
    private int programlength;
    private int currrentindex;
    public LinkedHashMap<String, Integer> Programaddress;
    public HashMap<String, ESTAB> estab;
    public LinkedHashMap<Integer, objc> objectcode;
    private ArrayList<MODI> moditab;
    public Register register;
    public int Length;

    /**
     * resourcemanager와 관련된 변수
     */

    /**
     * 생성자, 싱글톤
     */
    private ResourceManager() {
        memory = new byte[2<<16];
        for (int i=0; i < memory.length; i++) {
            memory[i] = (byte) 0xFF;
        }
        startaddress=0;
        programlength=0;
        currrentindex=0;
        Programaddress = new LinkedHashMap<String, Integer>();
        estab = new HashMap<String, ESTAB>();
        objectcode = new LinkedHashMap<Integer, objc>();
        moditab = new ArrayList<MODI>();
        register = new Register();
        Length=0;
    }

    public static ResourceManager getInstance() {
        if (instance == null) {
            instance = new ResourceManager();
        }
        return instance;
    }

    /**
     * 반환함수 만들어도 돼
     */

    /**
     * objectcodeloader와 연결
     */

    /**
     * ESTAB도 만들고
     * Programaddress 도 만들고
     * startaddress도 조정하고
     * 이후에 programlength 저장된 값을 통해 컨트롤섹션이 오면 조정합니다.
     * @param programname
     * @param Start
     * @param length
     */
    public void Header(String programname, int Start, int length) {
        startaddress = startaddress + programlength;
        programlength = length;
//        System.out.println(startaddress+length);

        /**
         * ESTAB 제작
         * 주소는 시작 주소로 보정
         */
        ESTAB estable = new ESTAB(programname, startaddress+Start, length);
        estab.put(programname, estable);

        /**
         * Programaddress 리스트도 만들고
         */
        Programaddress.put(programname, startaddress+Start);
    }

    /**
     * ESTAB만들기
     * @param symbolname
     * @param address
     */
    public void Def(String symbolname, int address) {
        ESTAB estable = new ESTAB(symbolname, startaddress+address);
        estab.put(symbolname, estable);
    }

    /**
     * 메모리 배열에 올리고
     * 만약 주소의 차이가 있으면 0xff로 채우자구
     * @param start
     * @param length
     * @param text
     */
    public void Text(int start, int length, byte[] text) {
//        System.out.println(currrentindex);
        if (currrentindex!=startaddress+start) {
            while (currrentindex<startaddress+start) {
                memory[currrentindex++] = (byte) 0xFF;
            }
        }
        System.arraycopy(text, 0, memory, currrentindex, length);
        currrentindex = currrentindex + length;
        Length = currrentindex;
//        System.out.println(currrentindex);
    }

    /**
     * modi에 관련된 자료구조 추가
     * @param symbol
     * @param address
     * @param bit
     * @param operand
     */
    public void Modi(String symbol, int address, int bit, char operand) {
        MODI modi = new MODI(symbol, address+startaddress, bit, operand);
        moditab.add(modi);
    }

    /**
     * moditab을 활용하여 memory 조정
     * address로 이동, bit가 5인지6인지 확인, 오퍼랜드 확인, 더하고 빼기
     */
    public void text_modify() {
        int i=0;
        for (MODI modi : moditab) {
//            System.out.println(i++);
            String symbol = modi.getSymbol();
            int address = modi.getAddress();
            int bit = modi.getBit();
            char operand = modi.getOperand();

            // 조정할 값
            int value = estab.get(symbol).getAddress();
//            System.out.println(value);

//            System.out.println("operand"+operand+"  symbol:"+estab.get(symbol).getName());
            data_modify(value, address, bit, operand);
        }

//        for(int i=0; i<startaddress+programlength; i++) {
//            System.out.println(String.format("%02X", memory[i]));
//        }
    }

    /**
     * 비트가 5라면 4형식, 6이라면 word일텐데 결국 3개를 가져오긴 해야하네
     * @param value
     * @param address
     * @param bit
     * @param operand
     */
    public void data_modify(int value, int address, int bit, char operand) {
        byte[] arr = new byte[3];
        arr[0] = memory[address];
        arr[1] = memory[address+1];
        arr[2] = memory[address+2];
        // 복사 완료

        if (bit == 5 || bit == 6) {
            int intValue = ((arr[0] & 0xFF) << 16) | ((arr[1] & 0xFF) << 8) | (arr[2] & 0xFF);

            if (operand == '+') {
//                System.out.println("+");
                intValue += value;
            } else if (operand == '-') {
//                System.out.println("-");
                intValue -= value;
            }

            arr[0] = (byte) ((intValue >> 16) & 0xFF);
            arr[1] = (byte) ((intValue >> 8) & 0xFF);
            arr[2] = (byte) (intValue & 0xFF);

            // 원래 메모리 배열에 복사
            memory[address] = arr[0];
            memory[address + 1] = arr[1];
            memory[address + 2] = arr[2];
        }
    }


    /**
     * memory를 읽어서 첫글자를 읽어->op코드를 판별하고 -> size확인이가능하지
     * 2면 size 2로 잡아서하고
     * 3이면 nixbpe 확인해서 3인지 4인지 확인
     *
     */
    public void parseobjectcode() throws IOException {
        InstructionParser instparser = new InstructionParser();
        ArrayList<InstructionParser.Instruction> insttable = new ArrayList<>();
        insttable = instparser.parseInstructions("inst.txt");

        // 0부터 차례대로 순환
        //454f46, f1, 000000, 05 빽고 저장해야해
        // 만나면 programaddress 저장한걸로 넘기면 되지 않을까
        int index=0;
//        System.out.println(startaddress+programlength);
        while (index <= startaddress+programlength) {
//            System.out.println(memory[index]);
            // 이 코드에서만
            if (memory[index]==(byte)0xff) {
                index++;
                continue;
            }
            if (memory[index]==(byte)0x45) {
                index = Programaddress.get("RDREC");
                continue;
            }
            if (memory[index]==(byte)0xF1) {
                index = Programaddress.get("WRREC");
                continue;
            }
            if (memory[index]==(byte)0x05) {
                break;
            }
            int opcode = memory[index] & 0xFC;
            int size =0;
            String name=null;
            for (InstructionParser.Instruction instruction : insttable) {
                if (instruction.getOpcode() == opcode) {
                    size = instruction.getFormat();
                    name = instruction.getName();
                    break;
                }
            }
            if (size==3) {
                if ((memory[index+1]&0x10) > 0) {
                    size=4;
                }
            }
            byte[] segment = new byte[size];
            System.arraycopy(memory, index, segment, 0, size);
            parsebyte(segment, name, opcode, size, index);
            index += size;
        }
    }

    /**
     * opcode, nixbpe, address부분으로나누고 objc에 저장
     * 2형식을 따로 만들어야하네
     * @param data
     * @param op
     * @param opcode
     * @return
     */
    public void parsebyte(byte[] data, String op, int opcode, int size, int address) {
        int nixbpe = 0;
        int finalOp = 0;
        int address_dir = 0;
        objc obj = null;

        if (size==2) {
            finalOp = data[0] & 0xFF;
            int r1 = (data[1] & 0xF0) >> 4;
            int r2 = data[1] & 0x0F;
            //byte[] data, String op, int opcode, int nixbpe, int addressDir, int r1, int r2, int address, int size
            obj = new objc(data, op, finalOp, 0, 0, r1, r2, address, size);
            objectcode.put(address, obj);
//            System.out.println(obj.toString());
        }
        else if (size==3) {
            finalOp = data[0] & 0xFC;
            nixbpe = ((data[0] & 0x03) << 4) | ((data[1] & 0xF0) >> 4);
            address_dir = (((data[1] & 0x0F) << 8) | (data[2] & 0xFF));

//            if (((data[1] & 0x0F) << 8) & 0x08) > 0)
            if (((data[1]&0x0F) & 0x08) > 0) {
                address_dir = -4096 + address_dir;
            }

            //public objc(byte[] data, String name, int op, int bit, int addr, int siz)
            obj = new objc(data, op, opcode, nixbpe, address_dir, 0, 0, address, size);
            objectcode.put(address, obj);
//            System.out.println(obj.toString());
        }
        else if (size==4) {
            finalOp = data[0] & 0xFC;
            nixbpe = ((data[0] & 0x03) << 4) | ((data[1] & 0xF0) >> 4);
            address_dir = ((data[1] & 0x0F) << 16) | ((data[2] & 0xFF) << 8) | (data[3] & 0xFF);

            //public objc(byte[] data, String name, int op, int bit, int addr, int siz)
            obj = new objc(data, op, opcode, nixbpe, address_dir, 0, 0, address, size);
            objectcode.put(address, obj);
//            System.out.println(obj.toString());
        }
//        System.out.println(obj.toString());
    }

    /**
     * ESTAB를 위한 자료구조
     * 프로그램, 컨트롤 섹션 이름, 주소, 길이
     * 심볼 네임, 주소 (def에 선언되어 있는)
     *
     */
    public class ESTAB {
        private String name;
        private int address;
        private int length;
        public ESTAB(String name, int address, int length) {
            this.name = name;
            this.address = address;
            this.length = length;
        }
        public ESTAB(String name, int address) {
            this(name, address, 0); // 길이 기본값은 0
        }
        public String getName() {
            return name;
        }

        public int getAddress() {
            return address;
        }

        public int getLength() {
            return length;
        }

        @Override
        public String toString() {
            return "ESTAB [name=" + name + ", address=" + address + (length != 0 ? ", length=" + length : "") + "]";
        }
    }

    public class objc {
        byte[] objcode;
        String opcodename;
        int opcode;
        int nixbpe;
        int address_dir;
        int address;
        int size;
        int r1;
        int r2;

        public objc(byte[] data, String op, int opcode, int nixbpe, int addressDir, int r1, int r2, int address, int size) {
//            this.objcode = data;
            this.objcode = Arrays.copyOf(data, data.length);
            this.opcodename=op;
            this.opcode=opcode;
            this.nixbpe=nixbpe;
            this.address_dir = addressDir;
            this.address=address;
            this.size=size;
            this.r1=r1;
            this.r2=r2;
        }

        public String getOpcodename() {
            return opcodename;
        }
        public int getOpcode() {
            return opcode;
        }
        public int getNixbpe() {
            return nixbpe;
        }
        public int getAddress() {
            return address;
        }
        public int getSize() { return size; }
        public int getAddress_dir() { return address_dir; }
        public int getR1() { return r1; }
        public int getR2() { return r2; }

        public String toString() {
            StringBuilder sb = new StringBuilder();
            for (byte b : objcode) {
                sb.append(String.format("%02X", b));
            }
            String objcodeString = sb.toString().trim();
            return "opcode : "+objcodeString+", name : "+opcodename+", inst : "+opcode+", address: "+address+", size : "+size+
                    ", data : "+String.format("%04x", address_dir)+", r1 : "+r1+", r2 : "+r2;

        }
    }

    /**
     * String symbol, int address, int bit, char operand
     */
    public class MODI {
        String symbol;
        int address;
        int bit;
        char operand;
        public MODI(String _symbol, int _address, int _bit, char _operand) {
            symbol = _symbol;
            address = _address;
            bit = _bit;
            operand = _operand;
        }

        public String getSymbol() { return symbol; }
        public int getAddress() { return address; }
        public int getBit() { return bit; }
        public char getOperand() { return operand; }
    }

    /**
     * 레지스터 관련된
     */
    public class Register {
        int A;
        int X;
        int L;
        int B;
        int S;
        int T;
        int F;
        int PC;
        int SW;
        public Register() {
            A=0;
            X=0;
            L=0;
            B=0;
            S=0;
            T=0;
            F=0;
            PC=0;
            SW=0;
        }
        public void setA(int data) { A = data; }
        public int getA() { return A; }
        public void setX(int data) { X = data; }
        public int getX() { return X; }
        public void setL(int data) { L = data; }
        public int getL() { return L; }
        public void setB(int data) { B = data; }
        public int getB() { return B; }
        public void setS(int data) { S = data; }
        public int getS() { return S; }
        public void setT(int data) { T = data; }
        public int getT() { return T; }
        public void setF(int data) { F = data; }
        public int getF() { return F; }
        public void setPC(int data) { PC = data; }
        public int getPC() { return PC; }
        public void setSW(int data) { SW = data; }
        public int getSW() { return SW; }
    }
}