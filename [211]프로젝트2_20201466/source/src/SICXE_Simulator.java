import java.io.File;
import java.io.IOException;

/**
 * 여기선 gui에서 행동하는 함수들
 * input파일 로드, onestep, allstep
 */

public class SICXE_Simulator {
    private ObjectCodeLoader loader;
    private static InstructionExecutor executor;
    private static ResourceManager manager;

    // 생성자
    public SICXE_Simulator() {
        loader = new ObjectCodeLoader();
        executor = new InstructionExecutor();
        manager = ResourceManager.getInstance();
    }

    public void load(File inputfile) throws IOException {
        // 여기까진 당연히 오케이
        loader.load(inputfile);
//        manager.text_modify();
        manager.parseobjectcode();
    }

    /**
     * 이건 나중에 하자구
     */
    public static void oneStep() {
        System.out.println(manager.objectcode.get(manager.register.getPC()).toString());
        executor.excute(manager.objectcode.get(manager.register.getPC()));
    }

    public static void allStep() {
        while (manager.register.getPC()!=-1) {
            oneStep();
//            System.out.println(manager.register.getA());
//            System.out.println(manager.register.getX());
//            System.out.println(manager.register.getL());
//            System.out.println(manager.register.getB());
//            System.out.println(manager.register.getS());
//            System.out.println(manager.register.getT());
//            System.out.println(manager.register.getF());
//            System.out.println(manager.register.getPC());
//            System.out.println(manager.register.getSW());
//            System.out.println("");
        }
    }
}
