import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 * @author Enoch Jung (github.com/enochjung)
 * @file InstructionToken.java
 * @date 2024-05-05
 * @version 1.0.0
 *
 * @brief 조교가 구현한 SIC/XE 어셈블러 코드 구조 샘플
 */


public class InstructionToken extends Tokeninfo {
    public InstructionToken(String tokenString, int address, int size, Instruction inst, ArrayList<Operand> operands,
                            boolean nBit, boolean iBit, boolean xBit, boolean pBit, boolean eBit, byte op) {
        super(tokenString, address, size);
        _inst = inst;
        _op = op;
        _operands = operands;
        _nBit = nBit;
        _iBit = iBit;
        _xBit = xBit;
        _pBit = pBit;
        _eBit = eBit;
    }

    /**
     * 토큰의 iNdirect bit가 1인지 여부를 반환한다.
     *
     * @return N bit가 1인지 여부
     */
    public boolean isN() {
        return _nBit;
    }

    /**
     * 토큰의 Immediate bit가 1인지 여부를 반환한다.
     *
     * @return I bit가 1인지 여부
     */
    public boolean isI() {
        return _iBit;
    }

    /**
     * 토큰의 indeX bit가 1인지 여부를 반환한다.
     *
     * @return X bit가 1인지 여부
     */
    public boolean isX() {
        return _xBit;
    }

    /**
     * 토큰의 Base relative bit가 1인지 여부를 반환한다.
     *
     * @return B bit가 1인지 여부
     */
    public boolean isB() {
        return false;
    }

    /**
     * 토큰의 Pc relative bit가 1인지 여부를 반환한다.
     *
     * @return P bit가 1인지 여부
     */
    public boolean isP() {
        return _pBit;
    }

    /**
     * 토큰의 Extra bit가 1인지 여부를 반환한다.
     *
     * @return E bit가 1인지 여부
     */
    public boolean isE() {
        return _eBit;
    }

    public byte getOP() { return _op; }

    public ArrayList<Operand> getOperand() { return _operands; }

    public int calculateNixbpe() {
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

        return nixbpe;
    }

    /**
     * InstructionToken 객체의 정보를 문자열로 반환한다. 디버그 용도로 사용한다.
     */
    @Override
    public String toString() {
        String instName = _inst.getName();
        String operands = _operands.isEmpty() ? "(empty)"
                : (_operands.stream()
                .map(x -> x.toString())
                .collect(Collectors.joining("/")));
        String nixbpe = String.format("0b%d%d%d%d%d%d", _nBit ? 1 : 0, _iBit ? 1 : 0, _xBit ? 1 : 0, 0, _pBit ? 1 : 0,
                _eBit ? 1 : 0);
        String address = "0x";
        for (int i=0; i<4-address.length(); i++) {
            address = address + '0';
        }
        address = address + (Integer.toHexString(super.getAddress()));
        String size = Integer.toString(super.getSize());
        String op = Byte.toString(_op);
        return "InstructionToken{name:" + instName + ", op:" + op + ", operands:" + operands + ", nixbpe:" + nixbpe + ", address:" + address +
                ", size:" + size + "}";
    }

    private Instruction _inst;

    private byte _op;

    private ArrayList<Operand> _operands;

    private boolean _nBit;
    private boolean _iBit;
    private boolean _xBit;
    // private boolean _bBit; /** base relative는 구현하지 않음 */
    private boolean _pBit;
    private boolean _eBit;
}
