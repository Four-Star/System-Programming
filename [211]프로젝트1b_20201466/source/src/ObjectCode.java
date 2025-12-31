import java.util.ArrayList;
import java.util.Optional;

public class ObjectCode {
	public ObjectCode() {
		// TODO: 초기화.
	}

	/**
	 * ObjectCode 객체를 String으로 변환한다. Assembler.java에서 오브젝트 코드를 출력하는 데에 사용된다.
	 */
	@Override
	public String toString() {
		// TODO: toString 구현하기.
		return "<ObjectCode.toString()>";
	}

	class Define {
		Define(String symbolName, int address) {
			this.symbolName = symbolName;
			this.address = address;
		}

		String symbolName;
		int address;
	}

	class Text {
		Text(int address, String value) {
			this.address = address;
			this.value = value;
		}

		int address;
		String value;
	}

	class Modification {
		Modification(int address, int sizeHalfByte, String symbolNameWithSign) {
			this.address = address;
			this.sizeHalfByte = sizeHalfByte;
			this.symbolNameWithSign = symbolNameWithSign;
		}

		int address;
		int sizeHalfByte;
		String symbolNameWithSign;
	}

	// TODO: private field 선언.

	private Optional<String> _sectionName;
	private Optional<Integer> _startAddress;
	private Optional<Integer> _programLength;
	private Optional<Integer> _initialPC;

	private ArrayList<Define> _defines;
	private ArrayList<String> _refers;
	private ArrayList<Text> _texts;
	private ArrayList<Modification> _mods;
}
