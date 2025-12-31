import java.util.ArrayList;
import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;

public class StringToken {
	/**
	 * 소스 코드 한 줄에 해당하는 토큰을 초기화한다.
	 *
	 * @param input 소스 코드 한 줄에 해당하는 문자열
	 * @throws RuntimeException 소스 코드 컴파일 오류
	 */

	/**
	 *
	 * 토큰을 파싱해주는 함수입니다.
	 *
	 */
	public StringToken(String input) throws RuntimeException {
//		System.out.println(input);
		// TODO: Token 클래스의 field 초기화.
		this._label = Optional.of("no label");
		this._operator = Optional.of("no operator");
		this._operands = new ArrayList<>();
		this._comment = Optional.of("no comment");

		String[] tokens = input.split("\t"); // 공백으로 분할
		_operands = new ArrayList<>();
		/*
		 * gpt 코드 입니다.
		 */
		if (tokens != null) {
			if (tokens.length >= 1) {
				_label = Optional.of(tokens[0]);

//				System.out.println(_label);
			}

			if (tokens.length >= 2) {
				_operator = Optional.of(tokens[1]);
//				System.out.println(_operator);
			}

			if (tokens.length >= 3) {
				String[] operandTokens = tokens[2].split(",");
				if (operandTokens != null && operandTokens.length > 0) {
					_operands = new ArrayList<>(Arrays.asList(operandTokens));
				}
				if (!_operands.isEmpty()) {
//					System.out.println(_operands);
				}
			}

			if (tokens.length == 4) {
				// 주석을 모든 나머지 토큰으로 구성
				_comment = Optional.of(String.join(" ", Arrays.copyOfRange(tokens, 3, tokens.length)));
//				System.out.println(_comment);
			}

			// directive 인지 instruction인지 구분한 후에 대입

			calculateNixbpe();

		}
	}


	// TODO: 필요한 getter 구현하기.

	/**
	 * 토큰의 iNdirect bit가 1인지 여부를 반환한다.
	 *
	 * @return N bit가 1인지 여부
	 */
	public boolean isN() {
		// @가 있거나
		// sic/xe니까 #이 없을 때는 항상 1
		// TODO: 구현하기.
		if (_operands.isEmpty()) {
			return true;
		}
		if (!_operands.get(0).startsWith("#")) {
			return true;
		}

		return _operands.get(0).startsWith("@");
	}

	/**
	 * 토큰의 Immediate bit가 1인지 여부를 반환한다.
	 *
	 * @return I bit가 1인지 여부
	 */
	public boolean isI() {
		// #이 있거나
		// sic/xe니까 @이 없을 때는 항상
		// TODO: 구현하기.
		if (_operands.isEmpty()) {
			return true;
		}
		if (!_operands.get(0).startsWith("@")) {
			return true;
		}

		return _operands.get(0).startsWith("#");
	}

	/**
	 * 토큰의 indeX bit가 1인지 여부를 반환한다.
	 *
	 * @return X bit가 1인지 여부
	 */
	public boolean isX() {
		// 2번째 operand에 x가 있을 때
		// TODO: 구현하기.
		if (_operands.isEmpty()) {
			return false;
		}
		if (_operands.size() >= 2) {
			if (_operands.get(1).equals("X")) {
				return true;
			}
		}
		return false;
	}

	/*
	 * Base relative는 구현하지 않음.
	 * public boolean isB() {
	 * return false;
	 * }
	 */

	/**
	 * 토큰의 Pc relative bit가 1인지 여부를 반환한다.
	 *
	 * @return P bit가 1인지 여부
	 */
	public boolean isP() {
		// #숫자 가 오지 않으면 거의 모두
		// 다른 경우는?
		// TODO: 구현하기.
		if (_operands.isEmpty()) {
			return false;
		}

		if (_operands.get(0).startsWith("#")) {
			String numString = _operands.get(0).substring(1);
			return !numString.chars().allMatch(Character::isDigit);
		}
		if (_operator.get().startsWith("+")) {
			return false;
		}
		return true;
	}

	/**
	 * 토큰의 Extra bit가 1인지 여부를 반환한다.
	 *
	 * @return E bit가 1인지 여부
	 */
	public boolean isE() {
		// operator에 +로 시작할 때
		// TODO: 구현하기.
//		System.out.println(_operator.get().startsWith("+"));
		if (_operator.isEmpty()) {
			return false;
		}
		if (_operator.get().startsWith("+")) {
			return true;
		}
		return false;
	}

	/**
	 * gpt 코드
	 * 반환 함수로 nixbpe 비트를 만들어주는 함수입니다.
	 */
	public void calculateNixbpe() {
		int nixbpe = 0;

		// N 비트 계산
		if (isN()) {
			nixbpe |= 0b100000;
		}

		// I 비트 계산
		if (isI()) {
			nixbpe |= 0b010000;
		}

		// X 비트 계산
		if (isX()) {
			nixbpe |= 0b001000;
		}

		// B, P, E 비트 계산
		if (isP()) {
			nixbpe |= 0b000010;
		}
		if (isE()) {
			nixbpe |= 0b000001;
		}

		_nixbpe = Optional.of(nixbpe);
	}

	/**
	 * 토큰을 String으로 변환한다. 원활한 디버깅을 위해 기본적으로 제공한 함수이며, Assembler.java에서는 해당 함수를 사용하지
	 * 않으므로 자유롭게 변경하여 사용한다.
	 * 아래 함수는 피연산자에 X가 지정되었더라도 _operands는 X를 저장하지 않고 X bit만 1로 변경한 상태를 가정하였다.
	 */
	@Override
	public String toString() {
		String label = _label.orElse("(no label)");
		String operator = (isE() ? "+ " : "") + (_operator!=null ? _operator.get() : "(no operator)");
		String operand = (isN() ? "@" : "") + (isI() ? "#" : "")
				+ (_operands.isEmpty() ? "(no operand)" : _operands.stream().collect(Collectors.joining("/")))
				+ (isX() ? (_operands.isEmpty() ? "X" : "/X") : "");
//		String comment = _comment.orElse("(no comment)");
		String comment = (_comment != null) ? _comment.get() : "(no comment)";


		return label + '\t' + operator + '\t' + operand + '\t' + comment;
	}


	public Optional<String> getLabel() {
		return _label;
	}

	public Optional<String> getOperator() {
		// gpt
		return _operator;
	}


	public Optional<String> getComment() {
		return _comment;
	}
	public ArrayList<String> getOperands() {
		return _operands;
	}

//	public Optional<String> getLabel() {
//		return Optional.ofNullable(_label.orElse(null));
//	}
//
//	public Optional<String> getOperator() {
//		return Optional.ofNullable(_operator.orElse(null));
//	}
//
//	public Optional<String> getComment() {
//		return Optional.ofNullable(_comment.orElse(null));
//	}


	/** label */
	private Optional<String> _label;

	/** operator */
	private Optional<String> _operator;

	/** operand */
	private ArrayList<String> _operands;

	/** comment */
	private Optional<String> _comment;

	/** nixbpe 비트를 저장하는 변수 */
	private Optional<Integer> _nixbpe;
}
