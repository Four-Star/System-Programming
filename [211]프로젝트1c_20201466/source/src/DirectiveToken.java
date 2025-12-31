/**
 * @author Enoch Jung (github.com/enochjung)
 * @file DirectiveToken.java
 * @date 2024-05-05
 * @version 1.0.0
 *
 * @brief 조교가 구현한 SIC/XE 어셈블러 코드 구조 샘플
 */

import java.util.ArrayList;
import java.util.stream.Collectors;

public class DirectiveToken extends Tokeninfo {
    public DirectiveToken(String tokenString, int address, int size, Directive directive, ArrayList<Operand> operands) {
        super(tokenString, address, size);
        _directive = directive;
        _operands = operands;
    }

    /**
     * DirectiveToken 객체의 정보를 문자열로 반환한다. 디버그 용도로 사용된다.
     */
    @Override
    public String toString() {
        String directiveName = _directive.getName();
        String operands = _operands.isEmpty() ? "(empty)"
                : (_operands.stream()
                .map(x -> x.toString())
                .collect(Collectors.joining("/")));
        String address = "0x";
        for (int i=0; i<4-address.length(); i++) {
            address = address + '0';
        }
        address = address + (Integer.toHexString(super.getAddress()).toUpperCase());
        return "DirectiveToken{name:" + directiveName + ", operands:" + operands + ", address:" + address + "}";
    }

    public Directive getDirective() {
        return _directive;
    }

    public ArrayList<Operand> getOperands() {
        return _operands;
    }

    private Directive _directive;

    private ArrayList<Operand> _operands;
}
