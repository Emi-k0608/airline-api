# Flight API - AWS Architecture

```mermaid
flowchart TB
    Internet["Internet"]
    IGW["Internet Gateway"]

    subgraph VPC["AWS VPC"]
        subgraph Public["Public Subnet"]
            EC2["EC2 - Spring Boot"]
            EC2SG["EC2 Security Group"]
        end

        subgraph DB["RDS Subnet Group"]
            RDS["RDS - PostgreSQL"]
            RDSSG["RDS Security Group"]
        end

        EC2 -->|"TCP 5432"| RDSSG
        RDSSG --> RDS
        EC2SG -.->|"Controls traffic"| EC2
    end

    Internet --- IGW
    IGW -.->|"Public subnet route"| EC2
```