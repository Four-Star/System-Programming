import java.util.ArrayList;
import java.util.Optional;

public class ObjectCode {
	public ObjectCode() {
		// TODO: 초기화.
		//ref이름 주고
		_sectionName = Optional.empty();
		//start나 csect나왔을 때주고
		_startAddress = Optional.empty();
		// 사이즈 더해가면서 주고
		_programLength = Optional.empty();
		// 얜 모르겠음
		_initialPC = Optional.empty();
		_linelength = Optional.empty();
		_enterdir = Optional.of(false);

		_headers = new ArrayList<Header>();
		_defines = new ArrayList<Define>();
		_refers = new ArrayList<Refer>();
		_texts = new ArrayList<Text>();
		_mods = new ArrayList<Modification>();
		_ends = new ArrayList<End>();
	}

	/**
	 * ObjectCode 객체를 String으로 변환한다. Assembler.java에서 오브젝트 코드를 출력하는 데에 사용된다.
	 */
	@Override
	public String toString() {
		// TODO: toString 구현하기.
		String object_code = "";
		String hexString = null;
		int count=0;
		// 1. 헤더
		object_code = object_code + "H";
		for (Header head : _headers) {
			hexString = String.format("%06X", head.start);
			object_code = object_code + head.name + hexString;

			hexString = String.format("%06X", head.end);
			object_code = object_code + hexString;
		}
		object_code = object_code + "\n";


		// 2. define
		for (Define define : _defines) {
			if (count==0) {
				object_code = object_code + "D";
			}
			object_code = object_code + define.symbolName;

			hexString = String.format("%06X", define.address);
			object_code = object_code + hexString;

			if (count==_defines.size()-1) {
				object_code = object_code + "\n";
			}
			count++;
		}


		// 3. ref
		count=0;
		for (Refer refer : _refers) {
			if (count==0) {
				object_code = object_code + "R";
			}
			object_code = object_code + refer.symbolName;

			count++;
		}


		// 4. text
		count=0;
		ArrayList<Integer> length = new ArrayList<>();
		length.add(0);
		int length_count=0;
		int len=0;
		for (Text txt : _texts) {

			if (txt.enter==true) {
				length.add(len);
				len=0;
			}

			len = len + txt.size;
			if (count==_texts.size()-1) {
				length.add(len);
			}
			count++;
		}
		count=0;
		length_count=1;
		for (Text text : _texts) {
			if (count==0 || text.enter==true) {
				object_code = object_code + "\n";

				object_code = object_code + "T";

				hexString = String.format("%06X", text.address);
				object_code = object_code + hexString;

				// 길이부분은 일단 패스
				hexString = String.format("%02X", length.get(length_count++));
				object_code = object_code + hexString;

				object_code = object_code + text.value;
			}
			else {
				object_code = object_code + text.value;
			}

			if (count==_texts.size()-1) {
				object_code = object_code + "\n";
			}
			count++;
		}


		// 5. mod
		count=0;
		for (Modification modification : _mods) {
			object_code = object_code + "M";

			hexString = String.format("%06X", modification.address);
			object_code = object_code + hexString;

			hexString = String.format("%02X", modification.sizeHalfByte);
			object_code = object_code + hexString;

			object_code = object_code + modification.symbolNameWithSign + "\n";
		}



		// 6. end
		count=0;
		for (End end : _ends) {
			if (count==0) {
				object_code = object_code + "E";
			}

			hexString = String.format("%06X", end.address);
			object_code = object_code + hexString;

			if (count==_ends.size()) {
				object_code = object_code + "\n";
			}
			count++;
		}
		object_code = object_code + '\n';

//		System.out.println(object_code);

		return object_code;
	}


	public void setSectionName(String sectionName) {
		_sectionName = Optional.of(sectionName);
	}

	public void setStartAddress(int address) {
		_startAddress = Optional.of(address);
	}

	public void setProgramLength(int length) {
		_programLength = Optional.of(length);
	}

	public void setLinelength(int length) { _linelength = Optional.of(length); }
	public void setEnterdir(boolean bool) { _enterdir = Optional.of(bool); }

	public void addDefineSymbol(String symbolName, int address) {
		_defines.add(new Define(symbolName, address));
	}

	public void addReferSymbol(String symbolName) {
		_refers.add(new Refer(symbolName));
	}

	public void addModification(String symbolNameWithSign, int address, int sizeHalfByte) {
		_mods.add(new Modification(address, sizeHalfByte, symbolNameWithSign));
	}

	public void addText(int address, String context, boolean enter, int length) {
		//해당 함수를 만들어줘야하네
		_texts.add(new Text(address, context, enter, length));
	}

	public void addHeader(String name, int start, int end) {
		_headers.add(new Header(name, start, end));
	}

	public void addEnd(int start) {
		_ends.add(new End(start));
	}



	public void setInitialPC(int address) {
		_initialPC = Optional.of(address);
	}

	class Header {
		Header(String name, int start, int end) {
			this.name = name;
			this.start = start;
			this.end = end;
		}
		String name;
		int start;
		int end;
	}
	class Define {
		Define(String symbolName, int address) {
			this.symbolName = symbolName;
			this.address = address;
		}

		String symbolName;
		int address;
	}

	class Refer {
		Refer(String symbolName) {
			this.symbolName = symbolName;
		}
		String symbolName;
	}

	class Text {
		Text(int address, String value, boolean enter, int size) {
			this.address = address;
			this.value = value;
			this.enter = enter;
			this.size = size;
		}

		int address;
		String value;
		boolean enter;
		int size;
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

	class End {
		End(int address) {
			this.address = address;
		}
		int address;
	}

	public Optional<String> getSectionName() {
		return _sectionName;
	}

	public Optional<Integer> getStartAddress() {
		return _startAddress;
	}

	public Optional<Integer> getProgramLength() {
		return _programLength;
	}

	public Optional<Integer> getInitialPC() {
		return _initialPC;
	}

	public Optional<Integer> getLinelengh() {
		return _linelength;
	}

	public Optional<Boolean> getEnterdir() {
		return _enterdir;
	}

	// TODO: private field 선언.

	private Optional<String> _sectionName;
	private Optional<Integer> _startAddress;
	private Optional<Integer> _programLength;
	private Optional<Integer> _initialPC;
	private Optional<Integer> _linelength;
	private Optional<Boolean> _enterdir;

	private ArrayList<Header> _headers;
	private ArrayList<Define> _defines;
	private ArrayList<Refer> _refers;
	private ArrayList<Text> _texts;
	private ArrayList<Modification> _mods;
	private ArrayList<End> _ends;
}
