import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ControlSection {
	/**
	 * pass1 작업을 수행한다. 기계어 목록 테이블을 통해 소스 코드를 토큰화하고, 심볼 테이블 및 리터럴 테이블을 초기화환다.
	 * 
	 * @param instTable 기계어 목록 테이블
	 * @param input     하나의 control section에 속하는 소스 코드. 마지막 줄은 END directive를 강제로
	 *                  추가하였음.
	 * @throws RuntimeException 소스 코드 컴파일 오류
	 */
	public ControlSection(InstructionTable instTable, ArrayList<String> input) throws RuntimeException {
		_instTable = instTable;
		SymbolTable symTab = new SymbolTable();
		LiteralTable litTab = new LiteralTable();

		List<StringToken> StringTokens = input.stream()
				.map(x -> new StringToken(x))
				.collect(Collectors.toList());

		ArrayList<Tokeninfo> tokensinfo = new ArrayList<Tokeninfo>();


		int locctr = 0;
		for (StringToken Token : StringTokens) {
//			System.out.println(Token);
			if (Token.getOperator().isEmpty()) {
				boolean isLabelEmpty = Token.getLabel().isEmpty();
				boolean isOperandEmpty = Token.getOperands().isEmpty();
				if (!isLabelEmpty || !isOperandEmpty) {
					throw new RuntimeException("missing operator\n\n" + Token.toString());
				}
				continue;
			}

			String operator = Token.getOperator().get();

			Optional<Instruction> optInst = instTable.search(operator);
			boolean isOperatorInstruction = optInst.isPresent();
			// 지시어가 아닐때
			if (isOperatorInstruction) {
				Tokeninfo tokeninfo = handlePass1InstructionStep(optInst.get(), Token, locctr, symTab, litTab);
				locctr += tokeninfo.getSize();
				tokensinfo.add(tokeninfo);
//				System.out.println(tokeninfo.toString()); /** 디버깅 용도 */
			}

			 //지시어일때
			else {
				if (Token.getLabel().get().equals(".")) {
				}
				else {
					Tokeninfo tokeninfo = handlePass1DirectiveStep(Token, locctr, symTab, litTab);
					locctr += tokeninfo.getSize();
					tokensinfo.add(tokeninfo);
//					System.out.println(tokeninfo.toString()); /** 디버깅 용도 */
				}
			}
		}

		_tokens = tokensinfo;
		_symbolTable = symTab;
		_literalTable = litTab;

		// TODO: pass1 수행하기.
	}

	/**
	 * pass2 작업을 수행한다. pass1에서 초기화한 토큰 테이블, 심볼 테이블 및 리터럴 테이블을 통해 오브젝트 코드를 생성한다.
	 * 
	 * @return 해당 control section에 해당하는 오브젝트 코드 객체
	 * @throws RuntimeException 소스 코드 컴파일 오류
	 */
	public ObjectCode buildObjectCode() throws RuntimeException {
		ObjectCode objCode = new ObjectCode();

		// TODO: pass2 수행하기.

		Optional<Symbol> optRepSymbol = _symbolTable.getRepSymbol();
		if (optRepSymbol.isEmpty())
			throw new RuntimeException("invalid operation");
		Symbol repSymbol = optRepSymbol.get();

		for (Tokeninfo token : _tokens) {
			if (token instanceof InstructionToken) {
				handlePass2InstructionStep(objCode, (InstructionToken) token, _symbolTable, _literalTable);
			} else if (token instanceof DirectiveToken) {
				handlePass2DirectiveStep(objCode, (DirectiveToken) token, repSymbol, _symbolTable, _literalTable);
			} else
				throw new RuntimeException("invalid operation");
//			System.out.println(objCode);
		}

		return objCode;
	}

	/**
	 * 심볼 테이블을 String으로 변환하여 반환한다. Assembler.java에서 심볼 테이블을 출력하는 데에 사용된다.
	 * 
	 * @return 문자열로 변경된 심볼 테이블
	 */
	public String getSymbolString() {
		return _symbolTable.toString();
	}

	/**
	 * 리터럴 테이블을 String으로 변환하여 반환한다. Assembler.java에서 리터럴 테이블을 출력하는 데에 사용된다.
	 * 
	 * @return 문자열로 변경된 리터럴 테이블
	 */
	public String getLiteralString() {
		return _literalTable.toString();
	}

	/**
	 * pass1에서 operator가 instruction에 해당하는 경우에 대해서 처리한다. label 및 operand에 출현한 심볼 및
	 * 리터럴을 심볼 테이블 및 리터럴 테이블에 추가하고, 문자열 형태로 파싱된 토큰을 InstructionToken으로 가공하여 반환한다.
	 *
	 * @param inst   기계어 정보
	 * @param token  문자열로 파싱된 토큰
	 * @param locctr location counter 값
	 * @param symTab 심볼 테이블
	 * @param litTab 리터럴 테이블
	 * @return 가공된 InstructionToken 객체
	 * @throws RuntimeException 잘못된 명령어 사용 방식.
	 */
	private static InstructionToken handlePass1InstructionStep(Instruction inst, StringToken token, int locctr,
															   SymbolTable symTab, LiteralTable litTab) throws RuntimeException {
		Instruction.Format format = inst.getFormat();
		Instruction.OperandType operandType = inst.getOperandType();

		int size = 0;
		int literal_size = 0;
		ArrayList<Operand> operands = new ArrayList<Operand>();
		boolean isN = false;
		boolean isI = false;
		boolean isX = false;
		boolean isP = false;
		boolean isE = false;

		/**
		 * 사이즈를 설정하고
		 * 심볼테이블과 리터럴 테이블에 추가햐였습니다.
		 */
		switch (format) {
			case TWO:
				// TODO: size = 2?;
				size = 2;
				break;

			case THREE_OR_FOUR:
				// TODO: size = 3 or 4?;
				String operator = token.getOperator().get();
				if (!operator.isEmpty()) {
					char firstChar = operator.charAt(0);
					if (firstChar == '+') {
						size = 4;
						isE = true;
					} else {
						size = 3;
						isE = false;
					}
				}
				break;

			default:
				throw new UnsupportedOperationException("not fully support InstructionInfo.Format");
		}

		// TODO: label을 심볼 테이블에 추가하기.
		String label = token.getLabel().get();
		if (!label.isEmpty()) {
			if (!label.equals(".")) {
				symTab.putLabel(label, locctr);
			}
		}


		switch (operandType) {
			case NO_OPERAND:
				// TODO: operand가 없어야 하는 경우에 대해서 처리하기.
				// 딱히 없는데 rsub말고
				size = 3;
				isN = true;
				isI = true;
				isX = false;
				isP = false;
				isE = false;
				break;

			// 3형식일수도 있고 4형식일 수도 있고
			case MEMORY:
				// TODO: operand로 MEMORY 하나만 주어져야 하는 경우에 대해서 처리하기.
				// 오퍼랜드 첫번째 꺼
				Operand.MemoryType memoryType = Operand.MemoryType.distinguish(token.getOperands().get(0));
//
				for (String memory : token.getOperands()) {
					Operand numOperand = new NumericOperand(memory);
					operands.add(numOperand);
				}
				isN = token.isN();
				isI = token.isI();
				isX = token.isX();
				isP = token.isP();
				isE = token.isE();
				switch (memoryType) {
					case NUMERIC:
						// TODO: operand로 상수 혹은 심볼이 주어지는 경우에 대해서 처리하기.
						break;

					case LITERAL:
						// TODO: operand로 리터럴이 주어지는 경우에 대해서 처리하기.
						ArrayList<String> literals = token.getOperands();
						String literal = literals.get(0);
						int length = literal.substring(literal.indexOf("'") + 1, literal.lastIndexOf("'")).length();

						if (literal.charAt(1) == 'C') {
							literal_size = length;
						}
						else if (literal.charAt(1) == 'X') {
							literal_size = length/2;
						}
						else {
							literal_size = 0;
						}
						litTab.putLiteral(literal, literal_size);
						break;

					default:
						throw new UnsupportedOperationException("not fully support Operand.MemoryType");
				}
				break;

			// 2형식
			case REG:
				// TODO: operand로 REGISTER 하나만 주어져야 하는 경우에 대해서 처리하기.
				isN = false;
				isI = false;
				isX = false;
				isP = false;
				isE = false;

				String regStr = token.getOperands().get(0);
				Operand.Register reg = Operand.Register.stringToRegister(regStr);
				Operand regOperand = new RegisterOperand(reg);
				operands.add(regOperand);
				break;

			// 2형식
			case REG1_REG2:
				// TODO: operand로 REGISTER 두개가 주어져야 하는 경우에 대해서 처리하기.
				isN = false;
				isI = false;
				isX = false;
				isP = false;
				isE = false;
				String reg1Str = token.getOperands().get(0);
				String reg2Str = token.getOperands().get(1);
				Operand.Register reg1 = Operand.Register.stringToRegister(reg1Str);
				Operand.Register reg2 = Operand.Register.stringToRegister(reg2Str);
				Operand reg1Operand = new RegisterOperand(reg1);
				Operand reg2Operand = new RegisterOperand(reg2);
				operands.add(reg1Operand);
				operands.add(reg2Operand);
				break;

			default:
				throw new UnsupportedOperationException("not fully support InstructionInfo.OperandType");
		}

		return new InstructionToken(token.toString(), locctr, size, inst, operands, isN, isI, isX, isP, isE, inst.getOpcode());
	}

	/**
	 * pass1에서 operator가 directive에 해당하는 경우에 대해서 처리한다. label 및 operand에 출현한 심볼을 심볼
	 * 테이블에 추가하고, 주소가 지정되지 않은 리터럴을 리터럴 테이블에서 찾아 주소를 할당하고, 문자열 형태로 파싱된 토큰을
	 * DirectiveToken으로 가공하여 반환한다.
	 *
	 * @param token  문자열로 파싱된 토큰
	 * @param locctr location counter 값
	 * @param symTab 심볼 테이블
	 * @param litTab 리터럴 테이블
	 * @return 가공된 DirectiveToken 객체
	 * @throws RuntimeException 잘못된 지시어 사용 방식.
	 */
	private static DirectiveToken handlePass1DirectiveStep(StringToken token, int locctr, SymbolTable symTab,
														   LiteralTable litTab) throws RuntimeException {
		String operator = token.getOperator().get();
		ArrayList<String> op = null;

		Directive directive;
		try {
			directive = Directive.stringToDirective(operator);
		} catch (RuntimeException e) {
			throw new RuntimeException(e.getMessage() + "\n\n" + token.toString());
		}

		int size = 0;
		ArrayList<Operand> operands = new ArrayList<Operand>();;
		String label = null;

		for (String dir : token.getOperands()) {
			Operand direc = new NumericOperand(dir);
			operands.add(direc);
		}

		switch (directive) {
			case START:
				// TODO: START인 경우에 대해서 pass1 처리하기.
				label = token.getLabel().get();
				if (!label.isEmpty()) {
					if (!label.equals(".")) {
						symTab.putLabel(label, locctr, label);
					}
				}
				break;

			case CSECT:
				// TODO: CSECT인 경우에 대해서 pass1 처리하기.
				/**
				 * 의도는 주소를 초기화 하고 싶었는데
				 *
				 */
//				size = -locctr;
				label = token.getLabel().get();
				if (!label.isEmpty()) {
					if (!label.equals(".")) {
						symTab.putLabel(label, locctr, label);
					}
				}
				break;

			case EXTDEF:
				// TODO: EXTDEF인 경우에 대해서 pass1 처리하기.

				break;

			case EXTREF:
				// TODO: EXTREF인 경우에 대해서 pass1 처리하기.
				op = token.getOperands();
				for (String oper : op) {
					String[] str = oper.split(",");
					for (String fin : str) {
						if (!fin.isEmpty() && !fin.equals(".")) {
							symTab.putRefer(fin);
						}
					}
				}
				break;

			case BYTE:
				// TODO: BYTE인 경우에 대해서 pass1 처리하기.
				// 사이즈 변경
				size = 1;
				label = token.getLabel().get();
				if (!label.isEmpty()) {
					if (!label.equals(".")) {
						symTab.putLabel(label, locctr);
					}
				}
				break;

			case WORD:
				// TODO: WORD인 경우에 대해서 pass1 처리하기.
				// 사이즈 변경
				size = 3;
				label = token.getLabel().get();
				if (!label.isEmpty()) {
					if (!label.equals(".")) {
						symTab.putLabel(label, locctr);
					}
				}
				break;

			case RESB:
				// TODO: RESB인 경우에 대해서 pass1 처리하기.
				// 사이즈 변경
				int b = Integer.parseInt(token.getOperands().get(0));
				size = b;
				label = token.getLabel().get();
				if (!label.isEmpty()) {
					if (!label.equals(".")) {
						symTab.putLabel(label, locctr);
					}
				}
				break;

			case RESW:
				// TODO: RESW인 경우에 대해서 pass1 처리하기.
				// 사이즈 변경
				int word = Integer.parseInt(token.getOperands().get(0));
				size = word * 3;
				label = token.getLabel().get();
				if (!label.isEmpty()) {
					symTab.putLabel(label, locctr);
				}
				break;

			case LTORG:
				// TODO: LTORG인 경우에 대해서 pass1 처리하기.
				/**
				 * 리터럴 테이블을 참조해서 주소를 바꾸고 싶었습니다.
				 *
				 */
				for (Literal literal : litTab.getUnassignedLiterals()) {
					if (!literal.getAddress().isPresent()) { // 주소가 할당되지 않은 리터럴인 경우
						literal.setAddress(locctr); // 현재의 locctr 값을 주소로 설정
						locctr += literal.getSize(); // 리터럴 크기만큼 locctr 증가
						size += literal.getSize();
					}
				}

				break;

			case EQU:
				// TODO: EQU인 경우에 대해서 pass1 처리하기.
				label = token.getLabel().get();
				op = token.getOperands();
				for (String string : op) {
					if (string.equals("*")) {
						if (!label.isEmpty()) {
							symTab.putLabel(label, locctr);
						}
					} else {
						if (string.contains("-")) {
							String[] parts = string.split("-");
							int value = 0;
							for (String part : parts) {
								if (!part.isEmpty()) {
									int symvalue = symTab.getAddress(part).get();
									if (value == 0) {
										value = symvalue;
									}
									else {
										value = value - symvalue;
									}
								}
							}
							symTab.putLabel(label, value);
						}

					}
				}

				break;

			case END:
				// TODO: END인 경우에 대해서 pass1 처리하기.
				/**
				 * 리터럴 테이블을 참조해서 주소를 바꾸고 싶었습니다.
				 *
				 */
				if (litTab.getUnassignedLiterals() != null) {
					for (Literal literal : litTab.getUnassignedLiterals()) {
						if (!literal.getAddress().isPresent()) { // 주소가 할당되지 않은 리터럴인 경우
							literal.setAddress(locctr); // 현재의 locctr 값을 주소로 설정
							locctr += literal.getSize(); // 리터럴 크기만큼 locctr 증가
							size += literal.getSize();
						}
					}
				}
				break;

			default:
				throw new UnsupportedOperationException("not fully support Directive");
		}

		return new DirectiveToken(token.toString(), locctr, size, directive, operands);
	}

	/**
	 * pass2에서 operator가 instruction인 경우에 대해서 오브젝트 코드에 정보를 추가한다.
	 *
	 * @param objCode 오브젝트 코드 객체
	 * @param token   InstructionToken 객체
	 * @throws RuntimeException 잘못된 심볼 객체 변환 시도.
	 */
	private static void handlePass2InstructionStep(ObjectCode objCode, InstructionToken token, SymbolTable symTab, LiteralTable litTab) throws RuntimeException {
		// 토큰에 있는 op코드, nixbpe, 심볼테이블의 주소로 계산

		boolean enter = false;
		int linecount = 0;
		byte op_code = 0;
		String opCodeHex = null;
		String nixbpeHex = null;
		String opBinary = null;
		String nixbpeBinary = null;
		String str = null;
		String name = null;
		String numberHex = null;
		int count=0;
		int nixbpe=0;
		int PC=0;
		int symboladdress=0, literaladdress=0;

		Symbol symbol;
		Literal literal;

		byte masked_op_code = 0;
		byte shifted_op_code = 0;

		int literal_dir = 0;


		switch (token.getSize()) {
			case (1) :
				break;

			case(2) :
				linecount = objCode.getLinelengh().get();
				if (linecount+token.getSize() > 30 || objCode.getEnterdir().get()==true) {
					enter=true;
					objCode.setLinelength(0);
				}

				// 얘는 OP코드 + 레지스터 + 레지스터
				op_code = token.getOP();
				opCodeHex = String.format("%02X", op_code);
				count=0;
				for (Operand oper : token.getOperand()) {
					count += 1;
					// gpt 코드
					if (oper instanceof RegisterOperand) {
						RegisterOperand regOper = (RegisterOperand) oper;
						int value = regOper.getValue();
						opCodeHex = opCodeHex + Integer.toHexString(value);
					}
					else {

					}
				}
				if (count == 1) {
					opCodeHex = opCodeHex + Integer.toHexString(0);
				}

				linecount = objCode.getLinelengh().get();
				if (linecount+token.getSize() > 30 || objCode.getEnterdir().get()==true) {
					enter=true;
					objCode.setLinelength(token.getSize());
				}

				objCode.setLinelength(objCode.getLinelengh().get()+token.getSize());
				objCode.addText(token.getAddress(), opCodeHex, enter, token.getSize());
				break;

			case(3) :
				// 얘는 op코드(6개) + nixbpe + 주소 계산
				// #숫자가 나오면 그냥 숫자
				// 다른건 해당 숫자(심볼테이블 - pc)
				// rsub의 경우 처리를 해주기
				PC = token.getAddress() + token.getSize();

				linecount = objCode.getLinelengh().get();
				if (linecount+token.getSize() > 30 || objCode.getEnterdir().get()==true) {
					enter=true;
					objCode.setLinelength(0);
				}

				if (objCode.getEnterdir().get()) {
					enter = true;
					objCode.setEnterdir(false);
				}

				// 끝 두개는 버려야해
				op_code = token.getOP();
				shifted_op_code = (byte) (op_code >> 2);
				opBinary = String.format("%6s", Integer.toBinaryString(shifted_op_code & 0x3F)).replace(' ', '0');

				nixbpe = token.calculateNixbpe();
				nixbpeBinary = String.format("%6s", Integer.toBinaryString(nixbpe & 0x3F)).replace(' ', '0');

				opBinary = opBinary + nixbpeBinary;

				int decimal = Integer.parseInt(opBinary, 2);
				opCodeHex = Integer.toHexString((decimal)).toUpperCase();


				if (opCodeHex.length() < 3) {
					opCodeHex = String.format("%03x", decimal); // 3자리로 맞추기 위해 앞에 0을 추가
				} else if (opCodeHex.length() > 3) {
					opCodeHex = opCodeHex.substring(opCodeHex.length() - 3); // 뒤에서부터 3자리만 사용
				}

				//주소 계산
				// searchsymbol으로 주소를 구하고 없으면 0, 다음 pc로 빼서 저장
				name = "rsub";
				if (token.getOP() != 0x4c) {
					NumericOperand a = (NumericOperand) token.getOperand().get(0);
					name = a.getNumeric();
				}

				char first = name.charAt(0);
				switch (first) {
					case '#' :
						name = name.substring(1);
						if (symTab.searchSymbol(name).isPresent()) {
							symbol = symTab.searchSymbol(name).get();
							symboladdress = symbol.getAddress();
							symboladdress = symboladdress-PC;
							System.out.println(symboladdress);

							numberHex = Integer.toHexString(symboladdress).toUpperCase();
							if (numberHex.length() < 3) {
								numberHex = String.format("%03X", Integer.parseInt(numberHex, 16));
							} else if (numberHex.length() > 3) {
								numberHex = numberHex.substring(numberHex.length() - 3);
							}

						}
						else {
							int number = Integer.parseInt(name);
							numberHex = Integer.toHexString(number).toUpperCase();
							if (numberHex.length() < 3) {
								numberHex = String.format("%03X", Integer.parseInt(numberHex, 16));
							} else if (numberHex.length() > 3) {
								numberHex = numberHex.substring(numberHex.length() - 3);
							}
						}

						break;

					case '=' :
						if (litTab.searchliteral(name).isPresent()) {
							literal = litTab.searchliteral(name).get();
							literaladdress = literal.getAddress().get();
							literaladdress = literaladdress-PC;

							numberHex = Integer.toHexString(literaladdress).toUpperCase();
							if (numberHex.length() < 3) {
								numberHex = String.format("%03X", Integer.parseInt(numberHex, 16));
							} else if (numberHex.length() > 3) {
								numberHex = numberHex.substring(numberHex.length() - 3);
							}
						}
						break;

					case '@' :
						name = name.substring(1);
						if (symTab.searchSymbol(name).isPresent()) {
							symbol = symTab.searchSymbol(name).get();
							symboladdress = symbol.getAddress();
							symboladdress = symboladdress-PC;
						}
						else {

						}

						numberHex = Integer.toHexString(symboladdress).toUpperCase();
						if (numberHex.length() < 3) {
							numberHex = String.format("%03X", Integer.parseInt(numberHex, 16));
						} else if (numberHex.length() > 3) {
							numberHex = numberHex.substring(numberHex.length() - 3);
						}
						break;

					default:
						if (symTab.searchSymbol(name).isPresent()) {
							symbol = symTab.searchSymbol(name).get();
							symboladdress = symbol.getAddress();
							symboladdress = symboladdress-PC;
						}
						else {
							if(!token.getOperand().isEmpty())
								throw new UnsupportedOperationException("해당 변수는 선언되어있지 않습니다.");
						}
						numberHex = Integer.toHexString(symboladdress).toUpperCase();
						if (numberHex.length() < 3) {
							numberHex = String.format("%03X", Integer.parseInt(numberHex, 16));
						} else if (numberHex.length() > 3) {
							numberHex = numberHex.substring(numberHex.length() - 3);
						}
						break;
				}

				opCodeHex = (opCodeHex + numberHex).toUpperCase();

				objCode.setLinelength(objCode.getLinelengh().get()+token.getSize());
				objCode.addText(token.getAddress(), opCodeHex, enter, token.getSize());

				break;

			case(4) :
				// 해당 오퍼랜드의 주소
				// 근데 얘는 보통 다른 프로그램에서 선언된 오퍼랜드 인 경우가 많음

				linecount = objCode.getLinelengh().get();
				if (linecount+token.getSize() > 30 || objCode.getEnterdir().get()==true) {
					enter=true;
					objCode.setLinelength(token.getSize());
				}

				if (objCode.getEnterdir().get()) {
					enter = true;
					objCode.setEnterdir(false);
				}

				// op코드하고 nixbpe는 그대로
				// 끝 두개는 버려야해
				op_code = token.getOP();
				shifted_op_code = (byte) (op_code >> 2);
				opBinary = String.format("%6s", Integer.toBinaryString(shifted_op_code & 0x3F)).replace(' ', '0');
//				System.out.println(opBinary);


				nixbpe = token.calculateNixbpe();
				nixbpeBinary = String.format("%6s", Integer.toBinaryString(nixbpe & 0x3F)).replace(' ', '0');

				opBinary = opBinary + nixbpeBinary;

				int decimal2 = Integer.parseInt(opBinary, 2);
				opCodeHex = Integer.toHexString((decimal2)).toUpperCase();


				if (opCodeHex.length() < 3) {
					opCodeHex = String.format("%03x", decimal2); // 3자리로 맞추기 위해 앞에 0을 추가
				} else if (opCodeHex.length() > 3) {
					opCodeHex = opCodeHex.substring(opCodeHex.length() - 3); // 뒤에서부터 3자리만 사용
				}

				// operand가 심볼테이블에 있는지 없는지 확인
				NumericOperand a = (NumericOperand) token.getOperand().get(0);
				name = a.getNumeric();

				if (symTab.searchSymbol(name).isPresent()) {
					symbol = symTab.searchSymbol(name).get();
					symboladdress = symbol.getAddress();
					if (symboladdress == -1) {
						numberHex = "00000";
						//modification 관련된거
						objCode.addModification("+"+name, token.getAddress()+1, numberHex.length());
					}
					else {
						// 이 예시에서는 그럴일 없을듯
						symboladdress = symboladdress-PC;
						numberHex = Integer.toHexString((symboladdress)).toUpperCase();
						if (numberHex.length() < 3) {
							numberHex = String.format("%03x", symboladdress); // 3자리로 맞추기 위해 앞에 0을 추가
						} else if (numberHex.length() > 3) {
							numberHex = numberHex.substring(numberHex.length() - 3); // 뒤에서부터 3자리만 사용
						}
					}
				}
				else {
					//error
					throw new UnsupportedOperationException("해당 변수는 선언되어있지 않습니다.");
				}

				opCodeHex = opCodeHex + numberHex;

				objCode.setLinelength(objCode.getLinelengh().get()+token.getSize());
				objCode.addText(token.getAddress(), opCodeHex, enter, token.getSize());

				break;

			default:
				throw new UnsupportedOperationException("not fully support InstructionInfo.OperandType");

		}
	}

	/**
	 * pass2에서 operator가 directive인 경우에 대해서 오브젝트 코드에 정보를 추가한다.
	 *
	 * @param objCode      오브젝트 코드 객체
	 * @param token        DirectiveToken 객체
	 * @param repSymbol    control section 명칭 심볼
	 * @param literalTable 리터럴 테이블
	 * @throws RuntimeException 잘못된 지시어 사용 방식.
	 */
	private static void handlePass2DirectiveStep(ObjectCode objCode, DirectiveToken token, Symbol repSymbol,
												 SymbolTable symTab, LiteralTable literalTable) throws RuntimeException {
		Directive directive = token.getDirective();
		String sectionName = repSymbol.getName();

		ArrayList<Operand> operands;
		NumericOperand numOperand;
		Symbol symbol;

		int symboladdress=0;
		int address=0;
		int size=0;
		int count=0;

		String buffer = null;
		String fin = null;
		String numberHex = null;

		boolean enter = false;

		char character;
		char charac;
		int ascii;

		int linecount=0;
		int length = 0;

		switch (directive) {
			case START:
				// 헤더 만들기, 아니지 시작주소하고 이름 만들기
				objCode.setSectionName(repSymbol.getName());
				objCode.setStartAddress(token.getAddress());
				objCode.setLinelength(0);
				objCode.setProgramLength(0);
				objCode.setInitialPC(0);
				break;

			case CSECT:
				objCode.setSectionName(repSymbol.getName());
				objCode.setStartAddress(token.getAddress());
				objCode.setLinelength(0);
				objCode.setProgramLength(0);
				objCode.setInitialPC(0);
				break;

			case EXTDEF:
				// TODO: EXTDEF인 경우에 대해서 pass2 처리하기.
				// objCode.addDefineSymbol(?, ?);
				for (Operand oper : token.getOperands()) {
					NumericOperand OP = (NumericOperand) oper;
					Symbol sym = symTab.searchSymbol(OP.getNumeric()).get();
					objCode.addDefineSymbol(sym.getName(), sym.getAddress());
				}

				break;

			case EXTREF:
				for (Operand oper : token.getOperands()) {
					NumericOperand OP = (NumericOperand) oper;
					objCode.addReferSymbol(OP.getNumeric());
				}
				break;

			case BYTE:
				// TODO: BYTE인 경우에 대해서 pass2 처리하기.
				// 줄을 넘길지 아닐지 판단해야해
				linecount = objCode.getLinelengh().get();
				if (linecount+token.getSize() > 30 || objCode.getEnterdir().get()==true) {
					enter=true;
					objCode.setLinelength(0);
				}

				if (objCode.getEnterdir().get()) {
					enter = true;
					objCode.setEnterdir(false);
				}

				NumericOperand buf = (NumericOperand) token.getOperands().get(0);

				buffer = buf.getNumeric().substring(2, buf.getNumeric().length()-1).toUpperCase();
				fin = "";
				length=0;

				if (buf.getNumeric().startsWith("X")) {
					fin = buffer.toUpperCase();
					length = buffer.length()/2;
				}
				if (buf.getNumeric().startsWith("C")) {
					for (int i=0; i<buffer.length(); i++) {
						character = buffer.charAt(i);
						ascii = (int) character;
						fin = fin + Integer.toHexString(ascii).toUpperCase();
					}
					length = buffer.length();
				}

				objCode.setLinelength(objCode.getLinelengh().get()+length);
				objCode.addText(token.getAddress(), fin, enter, length);
				break;

			case WORD:
				// TODO: WORD인 경우에 대해서 pass2 처리하기.
				linecount = objCode.getLinelengh().get();
				if (linecount+token.getSize() > 30 || objCode.getEnterdir().get()==true) {
					enter=true;
					objCode.setLinelength(0);
				}

				if (objCode.getEnterdir().get()) {
					enter = true;
					objCode.setEnterdir(false);
				}


				// C'ABC'가 올지 아니면 BUFEND-BUFFER 같은게 올지
				NumericOperand buf2 = (NumericOperand) token.getOperands().get(0);
				buffer = buf2.getNumeric();

				String[] buffers = buffer.split("-");

				count=0;
				for (String str : buffers) {
					if (symTab.searchSymbol(str).isPresent()) {
						symbol = symTab.searchSymbol(str).get();
						symboladdress = symbol.getAddress();
						if (symboladdress == -1) {
							if (count==0) {
								str = "+"+str;
							}
							else {
								str = "-"+str;
							}
							numberHex = "000000";
							//modification 관련된거
							objCode.addModification(str, token.getAddress(), numberHex.length());
						}
						else {
							// 이 예시에서는 그럴일 없을듯
						}
					}
					else {
						//error
					}
					count++;
				}
				objCode.setLinelength(objCode.getLinelengh().get()+token.getSize());
				objCode.addText(token.getAddress(), numberHex, enter, token.getSize());

				break;

			case LTORG:
				// TODO: LTORG인 경우에 대해서 pass2 처리하기.
				// 리터럴 테이블에서 확인을 한다음에
				// text에 추가

				count=0;
				literalTable.setLiteral_dir();

				for (Literal literal : literalTable.getLiteralMap().values()) {
					count++;
					linecount = objCode.getLinelengh().get();
					if (linecount+token.getSize() > 30 || objCode.getEnterdir().get()==true) {
						enter=true;
						objCode.setLinelength(0);
					}

					if (objCode.getEnterdir().get()) {
						enter = true;
						objCode.setEnterdir(false);
					}

					String lit = literal.getLiteral();

					buffer = lit.substring(3, lit.length()-1).toUpperCase();

					character = lit.charAt(1);
					fin="";
					if (character=='C') {
						for (int i=0; i<buffer.length(); i++) {
							charac = buffer.charAt(i);
							ascii = (int) charac;
							fin = fin + Integer.toHexString(ascii).toUpperCase();
						}
						length = buffer.length();
					}
					else if (character=='X') {
						fin = buffer.toUpperCase();
						length = buffer.length()/2;
					}

//					System.out.println(fin);

					objCode.setLinelength(objCode.getLinelengh().get()+length);
					objCode.addText(token.getAddress()-length, fin, enter, length);
				}
				break;

			case END:
				// TODO: END인 경우에 대해서 pass2 처리하기.
				linecount = objCode.getLinelengh().get();

				if (!literalTable.getLiteral_dir().isPresent()) {
					count=0;
					for (Literal literal : literalTable.getLiteralMap().values()) {
						count++;
						if (linecount+token.getSize() > 30 || objCode.getEnterdir().get()==true) {
							enter=true;
							objCode.setLinelength(0);
						}

						if (objCode.getEnterdir().get()) {
							enter = true;
							objCode.setEnterdir(false);
						}

						String lit = literal.getLiteral();

						buffer = lit.substring(3, lit.length() - 1).toUpperCase();

						character = lit.charAt(1);
						fin="";
						if (character == 'C') {
							for (int i = 0; i < buffer.length(); i++) {
								charac = buffer.charAt(i);
								ascii = (int) charac;
								fin = fin + Integer.toHexString(ascii).toUpperCase();
							}
							length = buffer.length();
						} else if (character == 'X') {
							fin = buffer.toUpperCase();
							length = buffer.length() / 2;
						}

						objCode.setLinelength(objCode.getLinelengh().get()+length);
						objCode.addText(token.getAddress()-length, fin, enter, length);
					}
				}

				// 리터럴 제외하고 해보면
				objCode.setProgramLength(token.getAddress());
				objCode.addHeader(repSymbol.getName(), objCode.getStartAddress().get(), objCode.getProgramLength().get());
				objCode.addEnd(objCode.getStartAddress().get());

				break;

			case RESB:
			case RESW:
			case EQU:
				// 처리할 동작이 없음.
				objCode.setEnterdir(true);
				break;

			default:
				throw new UnsupportedOperationException("not fully support Directive");
		}
	}

	/** 기계어 목록 테이블 */
	private final InstructionTable _instTable;

	/** 토큰 테이블 */
	private ArrayList<Tokeninfo> _tokens;

	/** 심볼 테이블 */
	private SymbolTable _symbolTable;

	/** 리터럴 테이블 */
	private LiteralTable _literalTable;

	private String _programname;
}