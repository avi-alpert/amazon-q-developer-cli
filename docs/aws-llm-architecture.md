# AWS LLM Architecture Diagram

This document illustrates a reference architecture for deploying LLM-based applications using AWS services.

## Architecture Overview

```mermaid
flowchart TB
    subgraph Client["Client Layer"]
        CLI["Amazon Q Developer CLI"]
        WebApp["Web Application"]
        MobileApp["Mobile App"]
    end

    subgraph Gateway["API Layer"]
        APIGW["Amazon API Gateway"]
        WAF["AWS WAF"]
    end

    subgraph Compute["Compute Layer"]
        subgraph LambdaFunctions["AWS Lambda Functions"]
            AuthLambda["Auth Handler"]
            RequestLambda["Request Processor"]
            ResponseLambda["Response Handler"]
            StreamLambda["Stream Handler"]
        end
    end

    subgraph LLM["LLM Layer"]
        subgraph Bedrock["Amazon Bedrock"]
            Claude["Claude Models"]
            Titan["Amazon Titan"]
            Llama["Llama Models"]
        end
        KB["Bedrock Knowledge Bases"]
        Agents["Bedrock Agents"]
    end

    subgraph Storage["Data Layer"]
        S3Raw["S3 - Raw Data"]
        S3Processed["S3 - Processed Data"]
        S3Models["S3 - Model Artifacts"]
        DynamoDB["DynamoDB - Sessions"]
        ElastiCache["ElastiCache - Response Cache"]
    end

    subgraph Vector["Vector Storage"]
        OpenSearch["Amazon OpenSearch<br/>Serverless"]
    end

    subgraph Security["Security & Identity"]
        Cognito["Amazon Cognito"]
        IAM["IAM Roles & Policies"]
        SecretsManager["Secrets Manager"]
    end

    subgraph Monitoring["Observability"]
        CloudWatch["CloudWatch Logs<br/>& Metrics"]
        XRay["AWS X-Ray"]
        CloudTrail["CloudTrail"]
    end

    subgraph VPC["VPC"]
        PrivateSubnet["Private Subnet"]
        NATGateway["NAT Gateway"]
        VPCEndpoints["VPC Endpoints"]
    end

    %% Client to Gateway
    CLI --> APIGW
    WebApp --> APIGW
    MobileApp --> APIGW
    WAF --> APIGW

    %% Gateway to Compute
    APIGW --> AuthLambda
    APIGW --> RequestLambda
    RequestLambda --> StreamLambda
    StreamLambda --> ResponseLambda

    %% Compute to LLM
    RequestLambda --> Bedrock
    StreamLambda --> Bedrock
    RequestLambda --> KB
    RequestLambda --> Agents

    %% Storage connections
    RequestLambda --> DynamoDB
    ResponseLambda --> DynamoDB
    RequestLambda --> ElastiCache
    KB --> S3Processed
    Agents --> S3Raw
    KB --> OpenSearch

    %% Security connections
    APIGW --> Cognito
    AuthLambda --> Cognito
    LambdaFunctions --> IAM
    LambdaFunctions --> SecretsManager

    %% Monitoring connections
    LambdaFunctions --> CloudWatch
    APIGW --> CloudWatch
    Bedrock --> CloudWatch
    LambdaFunctions --> XRay
    APIGW --> CloudTrail

    %% VPC connections
    LambdaFunctions --> VPCEndpoints
    VPCEndpoints --> PrivateSubnet
    PrivateSubnet --> NATGateway
```

## Component Details

### Client Layer
| Component | Purpose |
|-----------|---------|
| **Amazon Q Developer CLI** | Command-line interface for developer interactions with LLM |
| **Web Application** | Browser-based interface for end users |
| **Mobile App** | Native mobile application access |

### API Layer
| Component | Purpose |
|-----------|---------|
| **Amazon API Gateway** | REST/WebSocket API endpoints, request throttling, API versioning |
| **AWS WAF** | Web application firewall for protection against common exploits |

### Compute Layer
| Component | Purpose |
|-----------|---------|
| **Auth Handler** | Validates JWT tokens, manages user sessions |
| **Request Processor** | Prepares prompts, manages context, handles RAG retrieval |
| **Response Handler** | Post-processes LLM responses, applies guardrails |
| **Stream Handler** | Manages streaming responses for real-time interactions |

### LLM Layer
| Component | Purpose |
|-----------|---------|
| **Amazon Bedrock** | Managed service providing access to foundation models |
| **Claude/Titan/Llama** | Foundation models for various use cases |
| **Knowledge Bases** | RAG implementation with automatic chunking and embedding |
| **Bedrock Agents** | Autonomous agents for complex multi-step tasks |

### Data Layer
| Component | Purpose |
|-----------|---------|
| **S3 - Raw Data** | Original documents, training data |
| **S3 - Processed Data** | Chunked and prepared documents for RAG |
| **S3 - Model Artifacts** | Fine-tuned model weights, custom configurations |
| **DynamoDB** | Session state, conversation history, user preferences |
| **ElastiCache** | Response caching for frequently asked queries |

### Vector Storage
| Component | Purpose |
|-----------|---------|
| **Amazon OpenSearch Serverless** | Vector database for semantic search and RAG |

### Security & Identity
| Component | Purpose |
|-----------|---------|
| **Amazon Cognito** | User authentication, OAuth 2.0/OIDC support |
| **IAM Roles & Policies** | Fine-grained access control for AWS resources |
| **Secrets Manager** | Secure storage for API keys and credentials |

### Observability
| Component | Purpose |
|-----------|---------|
| **CloudWatch** | Centralized logging, metrics, and alarms |
| **AWS X-Ray** | Distributed tracing for latency analysis |
| **CloudTrail** | API audit logging for compliance |

### Network
| Component | Purpose |
|-----------|---------|
| **VPC** | Network isolation for compute resources |
| **Private Subnet** | Secure subnet for Lambda functions |
| **NAT Gateway** | Outbound internet access for private resources |
| **VPC Endpoints** | Private connectivity to AWS services |

## Data Flow

1. **Request Ingestion**: Client sends request through API Gateway with authentication
2. **Authorization**: Auth Lambda validates the request using Cognito
3. **Context Retrieval**: Request Processor queries DynamoDB for session context and OpenSearch for relevant documents
4. **LLM Invocation**: Prepared prompt is sent to Amazon Bedrock
5. **Response Streaming**: Stream Handler manages real-time response delivery
6. **Post-Processing**: Response Handler applies guardrails and formats output
7. **Session Update**: Conversation history is persisted to DynamoDB

## Security Considerations

- All data encrypted at rest (S3, DynamoDB, OpenSearch) and in transit (TLS 1.2+)
- VPC endpoints eliminate public internet exposure for AWS service calls
- IAM policies follow least-privilege principle
- WAF rules protect against OWASP Top 10 vulnerabilities
- CloudTrail provides complete API audit trail
- Bedrock Guardrails filter harmful content

## Scaling Characteristics

| Component | Scaling Model |
|-----------|---------------|
| API Gateway | Automatic (10,000 RPS default) |
| Lambda | Automatic (concurrent executions) |
| DynamoDB | On-demand or provisioned capacity |
| OpenSearch Serverless | Automatic based on workload |
| Bedrock | Managed throughput with quotas |
