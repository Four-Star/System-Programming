import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * 여기선 h, d, r, t, m, e 별로 나눠야해
 * 인자를 resource manaver에 전달해서 resource 매니저에서 처리하자
 * estab도 그냥 resourcemanager에서 만들자
 */

public class ObjectCodeLoader {
    private ResourceManager manager;
    private ArrayList<ArrayList<String>> programlines;

    private int programstartaddress;
    private int programlength;

    public ObjectCodeLoader() {
        manager = ResourceManager.getInstance();
        programlines = new ArrayList<ArrayList<String>>();
        programstartaddress=0;
        programlength=0;
    }

    /**
     * 파싱을 해야해 라인별로
     *
     * @param objectcode
     */
    public void load(File objectcode) throws IOException {
        programlines = getline(objectcode);

        for (ArrayList<String> lines : programlines) {
            programlength=0;
            for (String line : lines) {
                switch (line.charAt(0)) {
                    case 'H' :
                        Header(line);
                        break;
                    case 'D' :
                        Def(line);
                        break;
                    case 'R' :
                        Ref(line);
                        break;
                    case 'T' :
                        Text(line);
                        break;
                    case 'M' :
                        Modification(line);
                        break;
                    case 'E' :
                        End(line);
                        break;
                    default:
                        break;
                }
            }
//            manager.setlength(programstartaddress);
        }

        /**
         * modification 부분 조정을 위한 resourcemanager 호출
         */
        manager.text_modify();

//        int index=0;
//        while (index<manager.Length) {
//            System.out.println(String.format("%02X", manager.memory[index++]));
//        }
    }

    public ArrayList<ArrayList<String>> getline(File objectcode) throws IOException {
        String line = null;
        ArrayList<String> program = null;
        ArrayList<ArrayList<String>> programs = new ArrayList<ArrayList<String>>();

        BufferedReader br;
        br = new BufferedReader(new FileReader(objectcode));

        while ((line = br.readLine())!=null) {
            if (line.isEmpty()) {
                continue;
            }
            if (line.charAt(0)=='H') {
                program = new ArrayList<String>();
            }
            program.add(line);
            if (line.charAt(0)=='E') {
                programs.add(program);
            }
        }
        return programs;
    }

    /**
     * 이름, 시작주소, 길이를 resource manager에 전달
     * resource manager는 이걸로 estab도 만들고 메모리 할당하고, 다음 프로그램이 올 주소도 설정하고
     * @param line
     */
    public void Header(String line) {
        String programname = line.substring(1, 7).trim();
        int StartAddress = Integer.parseInt(line.substring(7, 13).trim(), 16) + programstartaddress;
        int length = Integer.parseInt(line.substring(13, 19).trim(), 16) + programstartaddress;

        /**
         * 여기에 resourcemanager 함수를 씁니다.
         */
        manager.Header(programname, StartAddress, length);
    }

    /**
     * estab에 나오는 심볼들을 여기서 추출합니다. 주소도 전달합니다.
     * @param line
     */
    public void Def(String line) {
        String def = line.substring(1);
        int index = 0;
        while (index < def.length()) {
            String symbolname = def.substring(index, index+6).trim();
            int address = Integer.parseInt(def.substring(index+6, index+12).trim(), 16)+programstartaddress;
            index = index + 12;
            /**
             * 여기에 resourcemanger 함수를 쓰기
             */
            manager.Def(symbolname, address);
        }
    }

    /**
     * 솔직히 필요는 없을거 같음
     * @param line
     */
    public void Ref(String line) {

    }

    /**
     * 시작주소, 길이, 데이터를 전달할 수 있어
     * 시작주소와 길이를 통해 resourcemanger에서 조정할 수 있음
     * @param line
     */
    public void Text(String line) {
        int start = Integer.parseInt(line.substring(1, 7), 16);
        int length = Integer.parseInt(line.substring(7, 9), 16);
        byte[] text = new byte[length];
        for (int i=0; i<length; i++) {
            int byteIndex = i*2;
            text[i] = (byte) Integer.parseInt(line.substring(9+byteIndex, 9+byteIndex+2), 16);
//            System.out.println(line.substring(9+byteIndex, 9+byteIndex+2));
        }

        /**
         * resource manager 함수 작성
         */
        manager.Text(start, length, text);
    }

    /**
     * 여기서는 위치 정보랑 symbol을 나누고 전달해서 조정 합니다.
     * resource manager에서는 이걸 저장할 테이블이 따로 있어야 할 듯
     * M00001805+BUFFER
     * @param line
     */
    public void Modification(String line) {
        int address = Integer.parseInt(line.substring(1, 7), 16);
        int bit = Integer.parseInt(line.substring(7, 9), 16);
        char operand = line.charAt(9);
        String symbol = line.substring(10);

        /**
         * resource manager 함수 호출
         */
        manager.Modi(symbol, address, bit, operand);
    }

    /**
     * 별 그건 사용처는 없을 거 같은데
     * 이 코드여서 그런가
     * @param line
     */
    public void End(String line) {
    }
}
