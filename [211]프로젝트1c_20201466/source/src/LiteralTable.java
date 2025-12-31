import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public class LiteralTable {
	/**
	 * 리터럴 테이블을 초기화한다.
	 */
	public LiteralTable() {
		literalMap = new HashMap<String, Literal>();
		literal_dir = Optional.empty();
	}

	/**
	 * 리터럴을 리터럴 테이블에 추가한다.
	 * 
	 * @param literal 추가할 리터럴
	 * @throws RuntimeException 비정상적인 리터럴 서식
	 */
	public void putLiteral(String literal, int size) throws RuntimeException {
		// TODO: 리터럴을 literalMap에 추가하기.
		// 이미 리터럴 테이블에 있는지 확인
		if (!literalMap.containsKey(literal)) {
			// 새로운 리터럴 객체 생성하여 추가
			Literal newLiteral = new Literal(literal, size);
			literalMap.put(literal, newLiteral);
		}
	}

	// TODO: 추가로 필요한 method 구현하기.

	public List<Literal> getUnassignedLiterals() {
		List<Literal> unassignedLiterals = new ArrayList<>();
		for (Literal literal : literalMap.values()) {
			if (!literal.getAddress().isPresent()) {
				unassignedLiterals.add(literal);
				return unassignedLiterals;
			}
		}
		return null;
	}

	/**
	 * 리터럴 테이블을 String으로 변환한다.
	 */
	@Override
	public String toString() {
		// TODO: 구현하기. Literal 객체의 toString을 활용하자.
		StringBuilder sb = new StringBuilder();
		for (Literal literal : literalMap.values()) {
			sb.append(literal.toString()).append("\n");
		}
		return sb.toString();
//		return "<LiteralTable.toString()>";
	}

	public Optional<Literal> searchliteral(String name) {
		// TODO: literalMap에서 name에 해당하는 심볼을 찾아 반환하기.
		Literal literal = literalMap.get(name);

		if (literal != null) {
			return Optional.of(literal);
		}
		else {
			return Optional.empty();
		}
	}

	public HashMap<String, Literal> getLiteralMap() { return literalMap; }

	public void setLiteral_dir() { literal_dir = Optional.of(1); }
	public Optional<Integer> getLiteral_dir() { return literal_dir; }

	/** 리터럴 맵. key: 리터럴 String, value: 리터럴 객체 */
	private HashMap<String, Literal> literalMap;
	private Optional<Integer> literal_dir;
}

class Literal {
	/**
	 * 리터럴 객체를 초기화한다.
	 * 
	 * @param literal 리터럴 String
	 */
	public Literal(String literal, int size) {
		// TODO: 리터럴 객체 초기화.
		this._literal = literal;
		this._address = Optional.empty();
		this._size = size;
	}

	/**
	 * 리터럴 String을 반환한다.
	 * 
	 * @return 리터럴 String
	 */
	public String getLiteral() {
		return _literal;
	}

	/**
	 * 리터럴의 주소를 반환한다. 주소가 지정되지 않은 경우, Optional.empty()를 반환한다.
	 * 
	 * @return 리터럴의 주소
	 */
	public Optional<Integer> getAddress() {
		return _address;
	}

	public void setAddress(int address) {
		this._address = Optional.of(address);
	}

	// TODO: 추가로 선언한 field에 대한 getter 작성하기.

	/**
	 * 리터럴을 String으로 변환한다. 리터럴의 address에 관한 정보도 리턴값에 포함되어야 한다.
	 */
	@Override
	public String toString() {
		// TODO: 리터럴을 String으로 표현하기.
		String hex = Integer.toHexString(_address.get()).toUpperCase();
		StringBuilder sb = new StringBuilder();
		sb.append("0x");
		for (int i=0; i<4-hex.length(); i++) {
			sb.append('0');
		}
		sb.append(hex);
		return _literal + "\t" + sb;
	}

	public int getSize() {
		return _size;
	}

	/** 리터럴 String */
	private String _literal;

	/** 리터럴 주소. 주소가 지정되지 않은 경우 empty */
	private Optional<Integer> _address;

	// TODO: 추가로 필요한 field 선언하기.

	private int _size;
}