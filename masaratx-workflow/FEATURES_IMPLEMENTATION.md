# Workflow Features Implementation

This document describes the three new features implemented for the masaratx Workflow system.

## 1. Attachment Validation Service (`validateAttachments`)

### Overview
Validates attachments against step requirements defined in `WorkflowStepDef.attachmentsJson`.

### Features
- **Required Attachments**: Validates that all mandatory attachments are present
- **File Type Validation**: Checks file types against allowed types (by MIME type or extension)
- **File Size Validation**: Enforces min/max file size limits
- **File Count Validation**: Enforces min/max number of files

### Configuration Format
```json
{
  "required": [
    {
      "name": "contract.pdf",
      "description": "Signed contract document",
      "allowedTypes": ["application/pdf"],
      "maxSize": 10485760,
      "mandatory": true
    }
  ],
  "allowedTypes": ["application/pdf", "image/png", "image/jpeg"],
  "maxFileSize": 10485760,
  "minFileSize": 1024,
  "minFiles": 1,
  "maxFiles": 10
}
```

### Usage
The service is automatically called when executing a step action. It validates attachments before allowing step completion.

### Example
```java
// Automatically called in WorkflowInstanceService.executeAction()
attachmentValidationService.validateAttachments(stepInstance);
```

---

## 2. Conditional Parallel Steps (`ConditionalParallelStepService`)

### Overview
**This is the most important feature** - enables intelligent step execution based on conditions and parallel groups.

### Features
- **Condition Evaluation**: Evaluates JSON conditions against workflow data
- **Parallel Execution**: Steps with the same `parallelGroup` execute concurrently
- **Sequential Execution**: Steps without a parallel group execute in order
- **Prerequisite Checking**: Ensures prerequisite steps are completed before activating next steps
- **Dynamic Step Activation**: Only activates steps whose conditions are met

### Condition Operators Supported
- **Comparison**: `equals`, `notEquals`, `greaterThan`, `lessThan`, `greaterThanOrEqual`, `lessThanOrEqual`
- **String**: `contains`, `startsWith`, `endsWith`
- **Collection**: `in`, `notIn`
- **Null**: `isNull`, `isNotNull`
- **Logical**: `AND`, `OR`, `NOT` (supports nested conditions)

### Configuration Format

#### Step Conditions (`conditionsJson` in `WorkflowStepDef`):
```json
{
  "operator": "AND",
  "conditions": [
    {
      "field": "user.role",
      "operator": "equals",
      "value": "MANAGER"
    },
    {
      "field": "amount",
      "operator": "greaterThan",
      "value": 10000
    }
  ]
}
```

#### Simple Condition:
```json
{
  "field": "status",
  "operator": "equals",
  "value": "APPROVED"
}
```

#### Parallel Group Configuration:
- Set `parallelGroup` field in `WorkflowStepDef` to the same value for steps that should run in parallel
- Steps without `parallelGroup` execute sequentially

### Usage Example

**Workflow Definition:**
- Step 1: Initial Review (order: 1, no parallelGroup)
- Step 2: Manager Approval (order: 2, parallelGroup: "approval-group")
- Step 3: Compliance Check (order: 2, parallelGroup: "approval-group")
- Step 4: Final Approval (order: 3, no parallelGroup)

**Execution Flow:**
1. Step 1 executes first
2. When Step 1 completes, Steps 2 and 3 execute **in parallel** (same parallelGroup)
3. When **both** Steps 2 and 3 complete, Step 4 executes

**With Conditions:**
```json
// Step 2 conditions
{
  "field": "amount",
  "operator": "greaterThan",
  "value": 50000
}

// Step 3 conditions
{
  "field": "riskLevel",
  "operator": "equals",
  "value": "HIGH"
}
```

If `amount <= 50000`, Step 2 is skipped.
If `riskLevel != "HIGH"`, Step 3 is skipped.
Step 4 only executes if both Steps 2 and 3 complete (or are skipped).

### Integration
The service is automatically called:
- When creating a workflow instance (activates initial steps)
- When a step completes (activates next eligible steps)

```java
// Automatically called in WorkflowInstanceService
List<StepInstance> activatedSteps = conditionalParallelStepService.activateNextSteps(workflowInstance);
```

---

## 3. Sandbox Service

### Overview
Provides a secure, isolated environment for executing custom business logic with strict controls.

### Features

#### ✅ Time Limit
- Configurable maximum execution time per operation
- Default: 30 seconds
- Operations exceeding time limit are cancelled

#### ✅ No DB Direct Access
- Blocks dangerous Java classes and operations
- Prevents: `java.sql.*`, `javax.persistence.*`, `EntityManager`, file system access, etc.
- Scripts are validated before execution

#### ✅ Whitelisted APIs
- Only allows HTTP calls to approved endpoints
- Configurable per organization
- Blocks unauthorized API calls

#### ✅ Rate Limit
- Token bucket algorithm
- Configurable: calls per time window
- Default: 100 calls per minute
- Per-organization rate limiting

#### ✅ Retry Control
- Configurable retry attempts
- Exponential backoff
- Default: 3 retries with 1 second delay

### Supported Execution Types

#### 1. HTTP/API Calls
```json
{
  "type": "http",
  "timeLimitMs": 10000,
  "maxRetries": 3,
  "retryDelayMs": 1000,
  "rateLimit": 100,
  "rateWindowMinutes": 1,
  "http": {
    "url": "https://api.example.com/webhook",
    "method": "POST",
    "headers": {
      "Authorization": "Bearer token"
    },
    "body": {
      "workflowId": "${workflow.id}",
      "status": "${workflow.status}"
    }
  }
}
```

#### 2. Script Execution (JavaScript/Groovy)
```json
{
  "type": "script",
  "timeLimitMs": 5000,
  "script": {
    "language": "javascript",
    "code": "function transform(data) { return data.amount * 1.1; }"
  }
}
```

#### 3. Data Transformation
```json
{
  "type": "transform",
  "transform": {
    "operations": [
      {
        "operation": "set",
        "field": "totalAmount",
        "value": "${amount * 1.1}"
      },
      {
        "operation": "update",
        "field": "status",
        "value": "PROCESSED"
      }
    ]
  }
}
```

### Configuration in WorkflowActionDef
Set `businessLogicJson` field with the configuration above.

### Usage
```java
// Automatically called in WorkflowInstanceService.executeAction()
SandboxService.SandboxExecutionResult result = sandboxService.execute(
    actionDef.getBusinessLogicJson(),
    workflowInstance.getData(),
    workflowInstance.getOrganization().getId()
);
```

### Security Features
- **Script Validation**: Scans for dangerous patterns before execution
- **API Whitelisting**: Only approved endpoints can be called
- **Time Limits**: Prevents infinite loops and long-running operations
- **Rate Limiting**: Prevents abuse and DoS attacks
- **Isolated Execution**: No direct database or file system access

---

## Integration Summary

All three features are integrated into `WorkflowInstanceService`:

1. **Attachment Validation**: Called before step completion
2. **Conditional Parallel Steps**: Called when workflow starts and when steps complete
3. **Sandbox**: Called when executing actions with business logic

### Workflow Execution Flow

```
1. Create Workflow Instance
   └─> ConditionalParallelStepService activates initial steps (evaluates conditions)

2. User executes action on step
   └─> AttachmentValidationService validates attachments
   └─> SandboxService executes business logic (if configured)
   └─> Step completes
   └─> ConditionalParallelStepService activates next steps (evaluates conditions, handles parallel groups)
   └─> Check if workflow is complete
```

---

## Best Practices

### Conditional Parallel Steps
1. **Use meaningful parallel group names**: e.g., "approval-group", "review-group"
2. **Set clear conditions**: Make conditions specific and testable
3. **Order steps logically**: Lower order numbers execute first
4. **Test conditions**: Verify conditions work with actual workflow data

### Attachment Validation
1. **Define clear requirements**: Specify exact file names or patterns
2. **Set reasonable limits**: Don't set file sizes too small or too large
3. **Document requirements**: Add descriptions for each required attachment

### Sandbox
1. **Keep time limits reasonable**: 5-30 seconds for most operations
2. **Whitelist APIs carefully**: Only add trusted endpoints
3. **Monitor rate limits**: Adjust based on actual usage
4. **Test retry logic**: Ensure retries work correctly for transient failures

---

## Example: Complete Workflow Configuration

```json
{
  "code": "APPROVAL_WORKFLOW",
  "steps": [
    {
      "stepCode": "INITIAL_REVIEW",
      "stepOrder": 1,
      "attachmentsJson": {
        "required": [
          {
            "name": "document.pdf",
            "mandatory": true,
            "allowedTypes": ["application/pdf"],
            "maxSize": 10485760
          }
        ]
      }
    },
    {
      "stepCode": "MANAGER_APPROVAL",
      "stepOrder": 2,
      "parallelGroup": "approval-group",
      "conditionsJson": {
        "field": "amount",
        "operator": "greaterThan",
        "value": 10000
      }
    },
    {
      "stepCode": "COMPLIANCE_CHECK",
      "stepOrder": 2,
      "parallelGroup": "approval-group",
      "conditionsJson": {
        "field": "riskLevel",
        "operator": "equals",
        "value": "HIGH"
      }
    },
    {
      "stepCode": "FINAL_APPROVAL",
      "stepOrder": 3,
      "actions": [
        {
          "actionCode": "APPROVE",
          "businessLogicJson": {
            "type": "http",
            "timeLimitMs": 10000,
            "http": {
              "url": "https://api.example.com/notify",
              "method": "POST"
            }
          }
        }
      ]
    }
  ]
}
```

This workflow:
1. Requires a PDF document in the initial review
2. Only activates manager approval if amount > 10000
3. Only activates compliance check if riskLevel = "HIGH"
4. Manager approval and compliance check run in parallel (if both conditions met)
5. Final approval sends a webhook notification when approved

