# SPRING PLUS

## Level.0

필수 기능 구현 전, 설정 관련 문제를 해결합니다.

**JWTUtil이 secretKey에 대한 설정값을 주입받지 못하여 빈이 생성되지 못한 문제를 해결하였습니다.**  
로컬 프로필에 secretKey를 기재하여 로컬 환경에 한하여 secretKey를 따로 설정할 필요 없도록 하였습니다.

**datasource 관련 설정들을 추가하였습니다.**  
build.gradle에 H2 의존성이 있으므로 따로 설정하지 않아도 H2로 자동으로 설정되지만  
MySQL 의존성 또한 존재하여 H2는 테스트용으로 판단하고 MySQL로 datasource 관련 설정들을 진행하였습니다.  

MySQL을 쉽게 띄우고 지우기 위해 도커를 선택하였고 .yml로 DB 환경 구축을 편하게 하기 위해  
docker-compose.yml을 선택하여 MySQL 컨테이너를 띄웠습니다.  
우선 영속적으로 저장되어야 할 데이터가 보이지 않아 볼륨은 추가하지 않았습니다.

**JPA ddl-auto를 추가하였습니다.**  
DB에 테이블이 생성되지 않았으므로 추가해주기 위해 ddl-auto를 추가하였습니다.  
빠른 개발 및 확인을 위해 우선 ddl-auto를 사용하였고 이후 필요시 flyway와 같은 마이그레이션 툴로 변경합니다.

로컬에서 쿼리 로깅을 보기 위해 org.hibernate.SQL에 대한 로깅 레벨을 debug로 설정하였고  
바인딩된 파라미터 또한 볼 수 있도록 설정하였습니다.

