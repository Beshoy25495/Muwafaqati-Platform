# masaratx Report Service

Professional reporting service with support for multiple data sources and export formats.

## Features

- **Report Definitions**: Create and manage report templates
- **Multiple Data Sources**: SQL queries, REST APIs, or custom data sources
- **Multiple Export Formats**: PDF, Excel (XLSX), CSV, JSON
- **Execution History**: Track all report generations
- **Scheduled Reports**: Support for cron-based scheduling
- **Soft Delete**: Report definitions can be soft deleted
- **Organization Scoped**: Multi-tenant support

## Architecture

### Report Definition
Template that defines:
- Data source (SQL query, API endpoint, or custom)
- Parameters/filters
- Column definitions
- Formatting rules
- Export format
- Scheduling (optional)

### Report Execution
Tracks each report generation:
- Status (PENDING, IN_PROGRESS, COMPLETED, FAILED)
- Parameters used
- Generated file path
- Execution time
- Row count

## API Endpoints

### Report Definitions

```http
POST /api/report-definitions
X-Organization-Id: 1
Content-Type: application/json

{
  "code": "USER_ACTIVITY",
  "name": "User Activity Report",
  "category": "USER_ANALYTICS",
  "dataSourceType": "SQL",
  "querySql": "SELECT u.email, u.first_name, u.last_name, u.created_at FROM users u WHERE u.company_id = :companyId",
  "defaultFormat": "PDF"
}
```

```http
GET /api/report-definitions/organization/{organizationId}
GET /api/report-definitions/{id}
GET /api/report-definitions/code/{code}
PUT /api/report-definitions/{id}
DELETE /api/report-definitions/{id}
```

### Report Generation

```http
POST /api/reports/generate
X-Organization-Id: 1
Content-Type: application/json

{
  "reportDefinitionId": 1,
  "organizationId": 1,
  "exportFormat": "EXCEL",
  "parameters": {
    "companyId": 1,
    "fromDate": "2024-01-01",
    "toDate": "2024-12-31"
  }
}
```

```http
GET /api/reports/executions/{id}
GET /api/reports/executions/organization/{organizationId}
GET /api/reports/executions/{id}/download
```

## Usage Examples

### Creating a SQL-based Report

```json
{
  "code": "WORKFLOW_SUMMARY",
  "name": "Workflow Summary Report",
  "description": "Summary of all workflow instances",
  "category": "WORKFLOW_ANALYTICS",
  "dataSourceType": "SQL",
  "querySql": "SELECT w.code, COUNT(wi.id) as total_instances, COUNT(CASE WHEN wi.status = 'APPROVED' THEN 1 END) as approved FROM workflow_def w LEFT JOIN workflow_instance wi ON w.id = wi.workflow_def_id WHERE w.organization_id = :organizationId GROUP BY w.code",
  "defaultFormat": "EXCEL"
}
```

### Generating a Report

```bash
curl -X POST http://localhost:8085/api/reports/generate \
  -H "X-Organization-Id: 1" \
  -H "X-User-Id: 123" \
  -H "Content-Type: application/json" \
  -d '{
    "reportDefinitionId": 1,
    "organizationId": 1,
    "exportFormat": "PDF",
    "parameters": {
      "organizationId": 1
    }
  }'
```

### Downloading a Report

```bash
curl -X GET http://localhost:8085/api/reports/executions/1/download \
  -H "X-Organization-Id: 1" \
  --output report.pdf
```

## Export Formats

### PDF
- Professional formatting
- Headers and styling
- Best for printing and sharing

### Excel (XLSX)
- Styled headers
- Auto-sized columns
- Best for data analysis

### CSV
- Simple comma-separated format
- Best for data import/export

### JSON
- Structured data format
- Includes metadata
- Best for API integration

## Configuration

Add to `application.yml`:

```yaml
masaratx:
  report:
    storage-path: reports
    max-file-size-mb: 100
    retention-days: 30
```

## Database Schema

- `report_definition`: Report templates
- `report_execution`: Execution history

Both tables support soft delete for data retention.

## Best Practices

1. **Use meaningful report codes**: Use descriptive codes like `USER_ACTIVITY`, `WORKFLOW_SUMMARY`
2. **Parameterize queries**: Always use parameters instead of string concatenation
3. **Set appropriate retention**: Configure retention days based on business needs
4. **Monitor execution times**: Track slow reports and optimize queries
5. **Use scheduled reports**: For regular reports, enable scheduling

