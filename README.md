숭실대학교 시스템프로그래밍

# SIC/XE Assembler

SIC/XE 소스코드를 Object Program Code로 변환하는 어셈블러 구현 프로젝트입니다.

---

## 프로젝트 개요

- Control Section 방식의 SIC/XE 소스를 라인별로 파싱하여 Object Program Code로 변환하는 2-pass 어셈블러를 C언어로 구현합니다.
- 실제 코드의 동작 과정을 시뮬레이션할 수 있는 GUI Java 프로그램을 개발합니다.

---

## 입출력 예시

### 입력: `input.txt`

SIC/XE 어셈블리 소스코드.
```
COPY    START   0       COPY FILE FROM IN TO OUTPUT
        EXTDEF  BUFFER,BUFEND,LENGTH
        EXTREF  RDREC,WRREC
FIRST   STL     RETADR  SAVE RETURN ADDRESS
CLOOP   +JSUB   RDREC   READ INPUT RECORD
...
```

### 출력 1: `output_symtab.txt` (Pass 1 종료 후)

```
COPY    0
FIRST   0         +1 COPY
CLOOP   3         +1 COPY
BUFFER  33        +1 COPY
BUFEND  1033      +1 COPY
...
```

### 출력 2: `output_littab.txt` (Pass 1 종료 후)

```
=C'EOF'     30
=X'05'      1B
```

### 출력 3: `output_objectcode.txt` (Pass 2 종료 후)

```
HCOPY  000000001033
DBUFFER000033BUFEND001033LENGTH00002D
RRDREC WRREC
T0000001D1720274B1000000320232900003320074B1000003F2FEC0320160F2016
T00001D0D0100030F200A4B1000003E2000
T00003003454F46
M00000405+RDREC
M00001105+WRREC
M00002405+WRREC
E000000
...
```

---

## 시뮬레이터 GUI 예시
<img width="361" height="465" alt="image" src="https://github.com/user-attachments/assets/5772ccf5-5320-4072-93b6-6716c8a17c4f" />


---

## 모듈 상세 설명

### Visual Simulator
GUI와 관련된 동작만 수행합니다. 사용자 입력에 따라 `SIC/XE Simulator` 모듈의 메서드를 호출하고 그 결과를 화면에 표시합니다.

### SIC/XE Simulator
실질적인 시뮬레이터 로직을 담당합니다.
- Object code 로드 → `ObjectCode Loader` 위임
- 명령어 실행 → `Instruction Executor` 위임
- `Resource Manager` 객체를 필드로 보유하고 각 모듈 호출 시 전달

### Resource Manager
SIC/XE 가상 머신의 하드웨어 상태를 관리합니다.
- 메모리 영역 (Object code 적재용 배열)
- 레지스터 영역 (SIC 및 SIC/XE 레지스터 전체)

### ObjectCode Loader
Object code를 파싱하여 `Resource Manager`의 가상 메모리에 적재합니다.
- Header / Text / Modification / End 레코드 처리
- Control Section별 로드 및 링킹 처리

### Instruction Executor
명령어 종류에 따라 `Resource Manager`의 메모리 및 레지스터 상태를 변경합니다.
- Format 1 / 2 / 3 / 4 명령어 처리
- 실행 불가능한 경우 예외 발생
