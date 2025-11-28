# 다음과 같은 방식으로 생성된 프로젝트입니다.

1. toss payments LLM으로 결제 연동하기 page 참조
https://docs.tosspayments.com/guides/v2/get-started/llms-guide#토스페이먼츠-mcp-서버가-llm-에-제공하는-도구tools-목록

2. VSCode에 tosspayments-integration-guide 라는 MCP 서버 설치 
위 문서 내에 link가 있음

3. VSCode 의 공식 가이드 참고 : 위 문서 내에 link가 있음
https://code.visualstudio.com/docs/copilot/customization/mcp-servers

- VS Code 1.102 이상 필요
- copilot 계정 필요
- copilot 확장 설치 필요

4. VScode 의 copilot 채팅창에 요구사항 입력
#tosspayments-integration-guide 라고 입력하고, Claude Sonnet4 모델을 사용하고 다음과 같은 요구사항을 줌.
- 참고: GPT 4.1 모델을 사용하면 잘 안됨

입력 예시
```
#tosspayments-integration-guide toss 페이먼트 MCP 연동하여 결제 api 서버 만들기
- 결제요청 처리하는 API 서버
- 결제 요쳥, 결과 정보를 DB에 저장(mysql)
- 방법(간편페이, 카드), 카드사(토스/카카오페이/네이버페이, 신한/국민/삼성/우리/하나 등등) 정보와 기타 결제 관련 정보, 결제요청번호, 승인번호, 결제요청 결과, 결제금액 정보등을 이력으로 남길 것

요구사항대로 구현해줘. java, spring boot, gradle 을 써서 만들어줘
프로젝트도 만들고, 코드도 만들어 봐
```

그 후에는 계속 승인요청이 오고 허락을 해주면 결과 프로젝트가 만들어 짐

5. 결과물
- build 성공하고 실행되는데, 실제 연동이 되는지 테스트 해보진 않았음


