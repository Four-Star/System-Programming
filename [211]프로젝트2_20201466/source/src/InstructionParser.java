import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class InstructionParser {

    public static class Instruction {
        private String name;
        private String operands;
        private int format;
        private int opcode;

        public Instruction(String name, String operands, int format, int opcode) {
            this.name = name;
            this.operands = operands;
            this.format = format;
            this.opcode = opcode;
        }

        // Getters and toString method for printing
        public String getName() {
            return name;
        }

        public String getOperands() {
            return operands;
        }

        public int getFormat() {
            return format;
        }

        public int getOpcode() {
            return opcode;
        }

        @Override
        public String toString() {
            return "Instruction [name=" + name + ", operands=" + operands + ", format=" + format + ", opcode=" + opcode + "]";
        }
    }

    /**
     * inst.txt 파일을 읽고 Instruction 객체로 파싱하여 리스트에 저장하는 메서드
     *
     * @param filePath : 읽을 파일의 경로
     * @return 파싱된 Instruction 객체 리스트
     * @throws IOException 파일 읽기 중 예외 발생 시 던짐
     */
    public static ArrayList<Instruction> parseInstructions(String filePath) throws IOException {
        ArrayList<Instruction> instructions = new ArrayList<>();
        File file = new File(filePath);

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\s+"); // 공백으로 분리
                if (parts.length == 4) {
                    String mnemonic = parts[0];
                    String operands = parts[1];
                    int format;
                    int opcode;
                    try {
                        format = Integer.parseInt(parts[2]);
                        opcode = Integer.parseInt(parts[3], 16);
                    } catch (NumberFormatException e) {
                        System.err.println("Error parsing line: " + line);
                        continue;
                    }
                    Instruction instruction = new Instruction(mnemonic, operands, format, opcode);
                    instructions.add(instruction);
                } else {
                    System.err.println("Invalid line format: " + line);
                }
            }
        }
        return instructions;
    }
    public InstructionParser() {

    }
}
