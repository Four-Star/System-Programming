public class InstructionExecutor {
    private ResourceManager manager;
    /**
     * 같으면 1 아니면 < 이면 2 > 이면 3
     */
    private int comp_dir;
    private byte device;

    public InstructionExecutor() {
        manager = ResourceManager.getInstance();
        comp_dir=0;
        device=0;
    }

    /**
     * objc 만들어 둔거를 순회하면서 합니다.
     * 일단 하나만 받기, 왜냐 onestep이 있으니까
     */
    public void excute(ResourceManager.objc object) {
        String op = object.getOpcodename();

        // 일단 여기에서만 돌아가게 여기에 나오는 명령어만 확인해두기
        switch (op) {
            case "STL":
                stl(object);
                break;
            case "JSUB":
                jsub(object);
                break;
            case "LDA":
                lda(object);
                break;
            case "COMP":
                comp(object);
                break;
            case "JEQ":
                jeq(object);
                break;
            case "J":
                j(object);
                break;
            case "STA":
                sta(object);
                break;
            case "CLEAR":
                clear(object);
                break;
            case "LDT":
                ldt(object);
                break;
            case "TD":
                td(object);
                break;
            case "RD":
                rd(object);
                break;
            case "COMPR":
                compr(object);
                break;
            case "STCH":
                stch(object);
                break;
            case "TIXR":
                tixr(object);
                break;
            case "JLT":
                jlt(object);
                break;
            case "STX":
                stx(object);
                break;
            case "RSUB":
                rsub(object);
                break;
            case "LDCH":
                ldch(object);
                break;
            case "WD":
                wd(object);
                break;
            default:
                // 명령어가 일치하지 않을 때의 처리
                System.err.println("Unsupported operation: " + op);
                break;
        }
    }

    private void stl(ResourceManager.objc object) {
        manager.register.setL(manager.register.getPC());
        manager.register.setPC(manager.register.getPC()+object.getSize());

        // STL 명령어 처리
        int address = object.getAddress_dir()+manager.register.getPC();
        int l = manager.register.getL();

        manager.memory[address] = (byte) ((l >> 16) & 0xFF);
        manager.memory[address+1] = (byte) ((l >> 8) & 0xFF);
        manager.memory[address+2] = (byte) ((l) & 0xFF);
    }

    private void jsub(ResourceManager.objc object) {
        manager.register.setPC(manager.register.getPC()+object.getSize());
        // JSUB 명령어
        // 모두 4형식
        manager.register.setL(manager.register.getPC());
        manager.register.setPC(object.getAddress_dir());
    }

    private void lda(ResourceManager.objc object) {
        manager.register.setPC(manager.register.getPC()+object.getSize());
        // LDA 명령어 처리
        // #도 있음
        if ((object.getNixbpe() & 0x10) > 0 && (object.getNixbpe() & 0x20)==0) {
            manager.register.setA(object.getAddress_dir());
        }
        // 바이트 배열에 접근해야하네
        else {
            manager.register.setA(object.getAddress_dir() + manager.register.getPC());
        }

//        manager.register.setPC(manager.register.getPC()+object.getSize());
    }

    private void comp(ResourceManager.objc object) {
        manager.register.setPC(manager.register.getPC()+object.getSize());
        // COMP 명령어 처리
        if (manager.register.getA() == object.getAddress_dir()) {
            comp_dir = 1;
        }
        else if (manager.register.getA() < object.getAddress_dir()) {
            comp_dir = 2;
        }
        else {
            comp_dir = 3;
        }
        // 종료하기 위해서
        comp_dir = 1;
    }

    private void jeq(ResourceManager.objc object) {
        manager.register.setPC(manager.register.getPC()+object.getSize());

        // JEQ 명령어 처리
        if (comp_dir == 1) {
            manager.register.setPC(object.getAddress_dir()+manager.register.getPC());
        }
        else {
            manager.register.setPC(manager.register.getPC());
        }
    }

    private void j(ResourceManager.objc object) {
        manager.register.setPC(manager.register.getPC()+object.getSize());
        // J 명령어 처리
        // @이도 있음
        if ((object.getNixbpe() & 0x20) > 0 && (object.getNixbpe()&0x10)==0) {
            // 주소로 가서 받기
            int value = ((manager.memory[object.getAddress_dir()+manager.register.getPC()] & 0xFF)<< 16 |
                    (manager.memory[object.getAddress_dir()+manager.register.getPC()+1] & 0xFF)<< 8 |
                    (manager.memory[object.getAddress_dir()+manager.register.getPC()+2] & 0xFF));

            manager.register.setPC(value);
            // 종료
            manager.register.setPC(-1);
        }
        else {
            manager.register.setPC(object.getAddress_dir()+manager.register.getPC());
        }
    }

    private void sta(ResourceManager.objc object) {
        manager.register.setPC(manager.register.getPC()+object.getSize());
        // STA 명령어 처리
        int address = object.getAddress_dir()+manager.register.getPC();
        int a = manager.register.getA();

        manager.memory[address] = (byte) ((a >> 16) & 0xFF);
        manager.memory[address+1] = (byte) ((a >> 8) & 0xFF);
        manager.memory[address+2] = (byte) ((a) & 0xFF);
    }

    private void clear(ResourceManager.objc object) {
        // CLEAR 명령어 처리
        // a 0, x 1, s 4
        int reg = object.getR1();
        if (reg==0) {
            manager.register.setA(0);
        }
        else if (reg==1) {
            manager.register.setX(0);
        }
        else if (reg==2) {
            manager.register.setL(0);
        }
        else if (reg==3) {
            manager.register.setB(0);
        }
        else if (reg==4) {
            manager.register.setS(0);
        }
        else if (reg==5) {
            manager.register.setT(0);
        }
        else if (reg==6) {
            manager.register.setF(0);
        }
        else if (reg==8) {
            manager.register.setPC(0);
        }
        else if (reg==9) {
            manager.register.setSW(0);
        }
        else {
            System.out.println(reg);
        }

        manager.register.setPC(object.getSize()+manager.register.getPC());
    }

    private void ldt(ResourceManager.objc object) {
        manager.register.setPC(manager.register.getPC()+object.getSize());
        // LDT 명령어 처리
        // 4형식 또는 3형식
        if ((object.getNixbpe() & 0x01) > 0) {
            int value = ((manager.memory[object.getAddress_dir()] & 0xFF)<< 16 |
                    (manager.memory[object.getAddress_dir()+1] & 0xFF)<< 8 |
                    (manager.memory[object.getAddress_dir()+2] & 0xFF));


            manager.register.setT(value);
        }
        // 3형식
        else {
            int value = ((manager.memory[object.getAddress_dir()+manager.register.getPC()] & 0xFF)<< 16 |
                (manager.memory[object.getAddress_dir()+manager.register.getPC()+1] & 0xFF)<< 8 |
                (manager.memory[object.getAddress_dir()+manager.register.getPC()+2] & 0xFF));

            manager.register.setT(value);
        }
    }

    private void td(ResourceManager.objc object) {
        manager.register.setPC(manager.register.getPC()+object.getSize());
        // TD 명령어 처리
        comp_dir = 2;
        device = manager.memory[manager.register.getPC()+object.getAddress_dir()];
    }

    private void rd(ResourceManager.objc object) {
        manager.register.setPC(manager.register.getPC()+object.getSize());
        // RD 명령어 처리
        device = manager.memory[manager.register.getPC()+object.getAddress_dir()];
    }

    private void compr(ResourceManager.objc object) {
        manager.register.setPC(manager.register.getPC()+object.getSize());
        // COMPR 명령어 처리
        int a=object.getR1();
        int b=object.getR2();
        int front=0;
        int back=0;
        if (a==0) {
            front=manager.register.getA();
        }
        else if (a==1) {
            front=manager.register.getX();
        }
        else if (a==2) {
            front=manager.register.getL();
        }
        else if (a==3) {
            front=manager.register.getB();
        }
        else if (a==4) {
            front=manager.register.getS();
        }
        else if (a==5) {
            front=manager.register.getT();
        }
        else if (a==6) {
            front=manager.register.getF();
        }
        else if (a==8) {
            front=manager.register.getPC();
        }
        else if (a==9) {
            front=manager.register.getSW();
        }

        if (b==0) {
            back=manager.register.getA();
        }
        else if (b==1) {
            back=manager.register.getX();
        }
        else if (b==2) {
            back=manager.register.getL();
        }
        else if (b==3) {
            back=manager.register.getB();
        }
        else if (b==4) {
            back=manager.register.getS();
        }
        else if (b==5) {
            back=manager.register.getT();
        }
        else if (b==6) {
            back=manager.register.getF();
        }
        else if (b==8) {
            back=manager.register.getPC();
        }
        else if (b==9) {
            back=manager.register.getSW();
        }

        if (front==back) {
            comp_dir=1;
        }
        else if (front<back) {
            comp_dir=2;
        }
        else if (front>back) {
            comp_dir=3;
        }
    }

    private void tixr(ResourceManager.objc object) {
        manager.register.setPC(manager.register.getPC()+object.getSize());
        // TIXR 명령어 처리
        manager.register.setX(manager.register.getX()+1);

        int x = manager.register.getX();
        int t = manager.register.getT();

        if (x==t) {
            comp_dir=1;
        }
        else if (x<t) {
            comp_dir=2;
        }
        else {
            comp_dir=3;
        }
    }

    private void jlt(ResourceManager.objc object) {
        manager.register.setPC(manager.register.getPC()+object.getSize());
        short data = (short)object.getAddress_dir();
        // JLT 명령어 처리
        if (comp_dir == 2) {
            manager.register.setPC(data+manager.register.getPC());
        }
        else {
            manager.register.setPC(manager.register.getPC());
        }
    }

    private void stx(ResourceManager.objc object) {
        manager.register.setPC(manager.register.getPC()+object.getSize());
        // STX 명령어 처리
        if ((object.getNixbpe() & 0x01) > 0) {
            int address = object.getAddress_dir();
            int x = manager.register.getX();

            manager.memory[address] = (byte) ((x >> 16) & 0xFF);
            manager.memory[address+1] = (byte) ((x >> 8) & 0xFF);
            manager.memory[address+2] = (byte) ((x) & 0xFF);
        }
        //3형식
        else {
            int address = object.getAddress_dir()+manager.register.getPC();
            int x = manager.register.getX();

            manager.memory[address] = (byte) ((x >> 16) & 0xFF);
            manager.memory[address+1] = (byte) ((x >> 8) & 0xFF);
            manager.memory[address+2] = (byte) ((x) & 0xFF);
        }
    }

    private void rsub(ResourceManager.objc object) {
        // RSUB 명령어 처리
        manager.register.setPC(manager.register.getL());
    }

    private void stch(ResourceManager.objc object) {
        manager.register.setPC(manager.register.getPC()+object.getSize());
        // STCH 명령어 처리
        // 4형식이 있음
        if ((object.getNixbpe() & 0x01) > 0) {
            manager.memory[object.getAddress_dir()+manager.register.getX()] = (byte) manager.register.getA();
        }
        else {

        }
    }

    private void ldch(ResourceManager.objc object) {
        manager.register.setPC(manager.register.getPC()+object.getSize());
        // LDCH 명령어 처리
        if ((object.getNixbpe() & 0x01) > 0) {
            int value = manager.memory[object.getAddress_dir()+manager.register.getX()] & 0xFF;
            manager.register.setA(value);
        }
        else {

        }
    }

    private void wd(ResourceManager.objc object) {
        manager.register.setPC(manager.register.getPC()+object.getSize());
        // WD 명령어 처리
        device = manager.memory[manager.register.getPC()+object.getAddress_dir()];
    }
}
