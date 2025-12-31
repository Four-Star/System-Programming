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
//			System.out.println(Token.getLabel().get());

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
//					System.out.println("2");
				}
				else {
					Tokeninfo tokeninfo = handlePass1DirectiveStep(Token, locctr, symTab, litTab);
					locctr += tokeninfo.getSize();
					tokensinfo.add(tokeninfo);
//					System.out.println(tokeninfo.toString()); /** 디버깅 용도 */
				}
			}

//			_tokens = tokensinfo;
//			_symbolTable = symTab;
//			_literalTable = litTab;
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

//		Optional<Symbol> optRepSymbol = _symbolTable.getRepSymbol();
//		if (optRepSymbol.isEmpty())
//			throw new RuntimeException("invalid operation");
//		Symbol repSymbol = optRepSymbol.get();
//
//		for (Token token : _tokens) {
//			if (token instanceof InstructionToken) {
//				handlePass2InstructionStep(objCode, (InstructionToken) token);
//			} else if (token instanceof DirectiveToken) {
//				handlePass2DirectiveStep(objCode, (DirectiveToken) token, repSymbol, _literalTable);
//			} else
//				throw new RuntimeException("invalid operation");
//		}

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
					} else {
						size = 3;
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

		ArrayList<String> literal = token.getOperands();
		if (!literal.isEmpty()) {
			if (literal.get(0).startsWith("=")) {
				litTab.putLiteral(literal.get(0));
			}
		}


		switch (operandType) {
			case NO_OPERAND:
				// TODO: operand가 없어야 하는 경우에 대해서 처리하기.
				break;

			case MEMORY:
				// TODO: operand로 MEMORY 하나만 주어져야 하는 경우에 대해서 처리하기.

				String opd0 = "TODO";
				Operand.MemoryType memoryType = Operand.MemoryType.distinguish(opd0);

				switch (memoryType) {
					case NUMERIC:
						// TODO: operand로 상수 혹은 심볼이 주어지는 경우에 대해서 처리하기.

						break;

					case LITERAL:
						// TODO: operand로 리터럴이 주어지는 경우에 대해서 처리하기.

						break;

					default:
						throw new UnsupportedOperationException("not fully support Operand.MemoryType");
				}
				break;

			case REG:
				// TODO: operand로 REGISTER 하나만 주어져야 하는 경우에 대해서 처리하기.

				break;

			case REG1_REG2:
				// TODO: operand로 REGISTER 두개가 주어져야 하는 경우에 대해서 처리하기.

				break;

			default:
				throw new UnsupportedOperationException("not fully support InstructionInfo.OperandType");
		}

		return new InstructionToken(token.toString(), locctr, size, inst, operands, isN, isI, isX, isP, isE);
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

		Directive directive;
		try {
			directive = Directive.stringToDirective(operator);
		} catch (RuntimeException e) {
			throw new RuntimeException(e.getMessage() + "\n\n" + token.toString());
		}

		int size = 0;
		ArrayList<Operand> operands = new ArrayList<Operand>();;
		String label = null;

		switch (directive) {
			case START:
				// TODO: START인 경우에 대해서 pass1 처리하기.

				break;

			case CSECT:
				// TODO: CSECT인 경우에 대해서 pass1 처리하기.
				/**
				 * 의도는 주소를 초기화 하고 싶었는데
				 *
				 */
				label = token.getLabel().get();
				if (!label.isEmpty()) {
					if (!label.equals(".")) {
						symTab.putLabel(label, locctr);
					}
				}
				break;

			case EXTDEF:
				// TODO: EXTDEF인 경우에 대해서 pass1 처리하기.

				break;

			case EXTREF:
				// TODO: EXTREF인 경우에 대해서 pass1 처리하기.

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
//					System.out.println("1");
				}
				break;

			case LTORG:
				// TODO: LTORG인 경우에 대해서 pass1 처리하기.
				/**
				 * 리터럴 테이블을 참조해서 주소를 바꾸고 싶었습니다.
				 *
				 */
//				int literalAddress = locctr; // 리터럴의 주소를 LTORG가 나타나는 위치로 설정
//				for (Literal literal : litTab.getLiterals()) {
//					if (!literal.getAddress().isPresent()) { // 주소가 할당되지 않은 리터럴인 경우
//						literal.setAddress(literalAddress); // 주소 할당
//					}
//				}

				break;

			case EQU:
				// TODO: EQU인 경우에 대해서 pass1 처리하기.

				break;

			case END:
				// TODO: END인 경우에 대해서 pass1 처리하기.
				/**
				 * 리터럴 테이블을 참조해서 주소를 바꾸고 싶었습니다.
				 *
				 */
//				int literalAddress = locctr; // 리터럴의 주소를 LTORG가 나타나는 위치로 설정
//				for (Literal literal : litTab.getLiterals()) {
//					if (!literal.getAddress().isPresent()) { // 주소가 할당되지 않은 리터럴인 경우
//						literal.setAddress(literalAddress); // 주소 할당
//						literalAddress += literal.getSize(); // 다음 리터럴의 주소 계산
//					}
//				}
				break;

			default:
				throw new UnsupportedOperationException("not fully support Directive");
		}

		return new DirectiveToken(token.toString(), locctr, size, directive, operands);
	}

	/** 기계어 목록 테이블 */
	private final InstructionTable _instTable;

	/** 토큰 테이블 */
	private ArrayList<Tokeninfo> _tokens;

	/** 심볼 테이블 */
	private SymbolTable _symbolTable;

	/** 리터럴 테이블 */
	private LiteralTable _literalTable;
}