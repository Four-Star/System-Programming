import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Optional;

public class InstructionTable {
	/**
	 * 기계어 목록 파일을 읽어, 기계어 목록 테이블을 초기화한다.
	 * 
	 * @param instFileName 기계어 목록이 적힌 파일
	 * @throws FileNotFoundException 기계어 목록 파일 미존재
	 * @throws IOException           파일 읽기 실패
	 */
	public InstructionTable(String instFileName) throws FileNotFoundException, IOException {
		instructionMap = new HashMap<String, Instruction>();

		// TODO: fileName의 파일을 열고, 해당 내용을 파싱하여 instructionMap에 저장하기.

		ArrayList<String> data = new ArrayList<String>();

		File file = new File(instFileName);
		BufferedReader bufReader = new BufferedReader(new FileReader(file));

		String line = "";
		while ((line = bufReader.readLine()) != null)
			data.add(line);

		bufReader.close();

		data.forEach(x -> {
			String name = x.substring(0, x.indexOf('\t'));
			instructionMap.put(name, new Instruction(x));
		});

//		for (String item : data) {
//			InstructionInfo instructionInfo = new InstructionInfo(item); // InstructionInfo 인스턴스 생성
//			System.out.println(instructionInfo.getName()); // getName() 메서드 호출하여 출력
//		}

//		System.out.println(Integer.toHexString(search("LDS").get().getOpcode()));


	}

	/**
	 * 기계어 목록 테이블에서 특정 기계어를 검색한다.
	 *
	 * @param instructionName 검색할 기계어 명칭
	 * @return 기계어 정보. 없을 경우 empty
	 */
	public Optional<Instruction> search(String instructionName) {
		// TODO: instructionMap에서 instructionName에 해당하는 명령어의 정보 반환하기.

		/**
		 * 4형식일 때 +를 빼고 처리 할 수 있도록 하였습니다.
		 *
		 */
		char firstChar = instructionName.charAt(0);
		if (firstChar == '+') {
			// instructionName의 첫 번째 문자가 +이면 재귀적으로 호출하여 처리
			String subInstructionName = instructionName.substring(1);
			return search(subInstructionName);
		}

		Instruction instructionInfo = instructionMap.get(instructionName);

		if (instructionInfo != null) {
			return Optional.of(instructionInfo);
		}
		else {
			return Optional.empty();
		}
	}

	/** 기계어 목록 테이블. key: 기계어 명칭, value: 기계어 정보 */
	private HashMap<String, Instruction> instructionMap;
}