# Spring AI Agent 타입 그래프 데모 — 공고 분석 흐름

Spring AI Agent(실험 단계, 0.8.0)의 핵심 개념인 **타입 그래프(typed graph)**와 **체크포인트(checkpoint)**를,
샘플 공고 분석 흐름으로 실행해 보는 작은 백엔드 데모입니다.

> 범위: 운영 도입이 아니라 **설계 검증과 학습용 데모**입니다. 특정 기업의 지원 준비나 제출물이 아니며,
> 실제 개인정보와 비공개 채용 데이터는 쓰지 않고 샘플 입력만 사용합니다.

## 무엇을 보여주나

공고 분석을 두 단계로 나눈 타입 그래프로 실행합니다.

```
PHASE 1 (생성 단계)
  PostingInput ─▶ buildPrompt ─▶ modelCall ─▶ parse ─▶ checkpoint ─▶ ⏸ PAUSE
                                    │  └─ 도구 호출: matchSkills (Spring AI @Tool)
                                    └─ 모델 호출 (오프라인 ScriptedChatModel)

PHASE 2 (결정적 단계, 체크포인트에서 재개)
  CheckpointState ─▶ toolCompute ─▶ validate ─▶ report ─▶ AnalysisReport
                        점수·날짜 계산   가드레일 검증   보고서 조립
```

- 각 노드는 Java record로 입출력 타입을 선언합니다. 앞 노드의 출력 타입과 다음 노드의 입력 타입이
  어긋나면 런타임이 아니라 **컴파일 시점에** 잡힙니다.
- 모델 호출은 `ModelGraphAgent` + `ToolCallLoop`로 실행되고, 모델이 `@Tool` 메서드를 호출하는
  장면이 그대로 재현됩니다. 데모에서는 API 키 없이 돌릴 수 있게 `ScriptedChatModel`로
  모델 응답을 스크립트화했습니다. 실제 `ChatModel`로 교체해도 그래프 구조는 같습니다.
- 체크포인트 노드는 그래프 위치(`pausedAtNode`)와 지금까지의 타입 페이로드를 JSON 파일로 저장하고
  흐름을 멈춥니다. 이후 별도 실행(`resume`)이 그 파일을 읽어 **같은 지점부터** 이어서 실행합니다.

## 실행 방법

요구 환경: Java 21, Maven 3.9+

```bash
mvn test                      # 그래프 실행 + 체크포인트 재개를 검증하는 테스트
mvn package                   # 실행 가능한 jar 빌드

java -jar target/spring-ai-agent-demo-0.1.0.jar demo     # 1단계 실행 → 멈춤 → 재개까지 한 번에
java -jar target/spring-ai-agent-demo-0.1.0.jar run      # 1단계만 실행하고 체크포인트에서 멈춤
java -jar target/spring-ai-agent-demo-0.1.0.jar resume   # 체크포인트 파일에서 이어서 실행
```

`run` 후에는 `checkpoint.json`이 생깁니다. 파일을 열어 보면 어떤 상태가 살아남았는지 직접 확인할 수 있습니다.

## 설계 판단

### 1. 타입 그래프: 문자열 흐름 대신 계약으로 연결

자유로운 문자열 프롬프트 체인은 단계 사이의 계약이 런타임에야 드러납니다.
여기서는 `PostingInput → String → ExtractedPosting → CheckpointState → ToolResult → ValidationResult → AnalysisReport`
처럼 모든 간선(edge)이 타입으로 고정돼 있어, 단계 교체나 순서 변경의 영향이 컴파일러에 의해 검증됩니다.
노드 단위로 분리돼 있어 각 단계를 독립적으로 단위 테스트할 수 있습니다.

### 2. 결정적 단계와 생성 단계의 분리

모델은 **추출과 해석**만 맡습니다(공고 텍스트에서 요구 스킬·우대 스킬·경력을 뽑는 일).
점수 계산, 마감까지 남은 날짜, 합격/불합격 같은 **판정**은 체크포인트 뒤의 결정적 노드가
일반 코드로 수행합니다. 숫자와 판정은 모델이 만들지 않으므로 재현 가능하고, 검증 노드(가드레일)가
모델 출력이 이상해도 최종 판정을 지킵니다. 이것이 "통계 연산은 서버가, 해석은 LLM이"라는
이중 레이어 설계와 같은 철학입니다.

### 3. 체크포인트가 필요한 이유

긴 작업은 중간에 멈출 수 있어야 합니다: 프로세스가 죽거나, 사람 검수를 기다리거나, 외부 응답이 늦어질 때.
체크포인트는 대화 기록이 아니라 **그래프 실행 위치와 노드 페이로드 전체**를 저장하므로,
재개 시 처음부터 다시 돌리지 않고 멈춘 지점부터 이어집니다. 이 데모는 체크포인트를 명시적으로
파일에 써서 그 내용을 눈으로 확인할 수 있게 했습니다. Spring AI Agent에는 같은 역할을 하는
`CheckpointFeature`(인메모리·파일 스토어 제공)가 내장돼 있어, 실제 적용 시에는 그쪽으로 교체할 수 있습니다.

## 실험 단계 기술로서의 한계

- Spring AI Agent는 `spring-projects-experimental`에서 인큐베이팅 중인 **실험 프로젝트**입니다(0.8.0, 2026-12-03 발표).
  Spring AI 3.0(2027년 5월 예정)에 병합될 계획이며, 그전까지 API가 바뀔 수 있습니다.
- 체크포인트 스토어는 현재 인메모리와 파일만 제공됩니다. 운영 환경의 내구성 있는 저장소(DB 등)는 아직 없습니다.
- 따라서 이 데모는 "지금 운영에 넣는 코드"가 아니라, 타입 그래프·결정적 가드레일·체크포인트라는
  설계 개념이 실제로 어떻게 동작하는지 검증하고 면접 등에서 설명할 재료로 남기는 용도입니다.

## 구조

```
src/main/java/demo/
  DemoApplication.java        CLI 진입점 (run / resume / demo)
  PostingAnalysisGraph.java   타입 그래프 정의 (1단계·2단계)
  Domain.java                 노드 입출력 record 타입
  SkillTools.java             모델이 호출하는 @Tool (결정적 매칭)
  CheckpointStore.java        체크포인트 파일 저장/복원
src/test/java/demo/
  PostingAnalysisGraphTest.java  멈춤→재개 전체 흐름 검증
```
