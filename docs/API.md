# Prompt Vault API Documentation

This document describes the REST API endpoints available in Prompt Vault.

## Base URL

All API endpoints are prefixed with `/api`.

## Authentication

Currently, the API does not require authentication. For production deployments, consider adding authentication via Spring Security.

---

## Prompts API

### List All Prompts

```http
GET /api/prompts
```

**Query Parameters:**

| Parameter | Type   | Description                          |
|-----------|--------|--------------------------------------|
| search    | string | Optional. Fuzzy search term          |
| tagId     | long   | Optional. Filter by tag ID           |

**Response:**

```json
[
  {
    "id": 1,
    "title": "Code Review Assistant",
    "content": "You are a code reviewer. Please review the following code: {{code}}",
    "description": "Helps review code for best practices",
    "tags": [
      {
        "id": 1,
        "name": "coding",
        "color": "#3B82F6"
      }
    ],
    "currentVersion": 3,
    "createdAt": "2024-01-15T10:30:00Z",
    "updatedAt": "2024-01-20T14:22:00Z"
  }
]
```

### Get Single Prompt

```http
GET /api/prompts/{id}
```

**Response:** Single prompt object (same structure as above)

### Create Prompt

```http
POST /api/prompts
Content-Type: application/json
```

**Request Body:**

```json
{
  "title": "Email Writer",
  "content": "Write a professional email about {{topic}} to {{recipient}}",
  "description": "Generates professional emails",
  "tagIds": [1, 2]
}
```

**Response:** Created prompt object with `201 Created` status

### Update Prompt

```http
PUT /api/prompts/{id}
Content-Type: application/json
```

**Request Body:** Same as create

**Response:** Updated prompt object

### Delete Prompt

```http
DELETE /api/prompts/{id}
```

**Response:** `204 No Content`

---

## Prompt Versions API

### Get Version History

```http
GET /api/prompts/{id}/versions
```

**Response:**

```json
[
  {
    "id": 3,
    "versionNumber": 3,
    "content": "Current version content",
    "changeNote": "Added more context",
    "createdAt": "2024-01-20T14:22:00Z"
  },
  {
    "id": 2,
    "versionNumber": 2,
    "content": "Previous version content",
    "changeNote": "Fixed typo",
    "createdAt": "2024-01-18T09:15:00Z"
  }
]
```

### Get Specific Version

```http
GET /api/prompts/{id}/versions/{versionNumber}
```

### Compare Versions (Diff)

```http
GET /api/prompts/{id}/diff?from={fromVersion}&to={toVersion}
```

**Response:**

```json
{
  "fromVersion": 1,
  "toVersion": 2,
  "diff": "<diff output with additions and deletions>",
  "additions": 5,
  "deletions": 2
}
```

### Rollback to Version

```http
POST /api/prompts/{id}/rollback/{versionNumber}
```

**Response:** New prompt version created from the rollback

---

## Tags API

### List All Tags

```http
GET /api/tags
```

**Query Parameters:**

| Parameter | Type | Description                    |
|-----------|------|--------------------------------|
| parentId  | long | Optional. Filter by parent tag |

**Response:**

```json
[
  {
    "id": 1,
    "name": "development",
    "color": "#10B981",
    "parentId": null,
    "promptCount": 15
  },
  {
    "id": 2,
    "name": "python",
    "color": "#3776AB",
    "parentId": 1,
    "promptCount": 8
  }
]
```

### Create Tag

```http
POST /api/tags
Content-Type: application/json
```

**Request Body:**

```json
{
  "name": "javascript",
  "color": "#F7DF1E",
  "parentId": 1
}
```

### Update Tag

```http
PUT /api/tags/{id}
Content-Type: application/json
```

### Delete Tag

```http
DELETE /api/tags/{id}
```

---

## Variable Substitution API

### Substitute Variables

```http
POST /api/prompts/{id}/substitute
Content-Type: application/json
```

**Request Body:**

```json
{
  "variables": {
    "code": "function hello() { return 'world'; }",
    "language": "JavaScript"
  }
}
```

**Response:**

```json
{
  "originalContent": "Review this {{language}} code: {{code}}",
  "substitutedContent": "Review this JavaScript code: function hello() { return 'world'; }",
  "variablesUsed": ["code", "language"],
  "unusedVariables": []
}
```

### Extract Variables

```http
GET /api/prompts/{id}/variables
```

**Response:**

```json
{
  "variables": ["code", "language"],
  "promptId": 1
}
```

---

## Error Responses

All endpoints return standard error responses:

```json
{
  "timestamp": "2024-01-20T14:22:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Prompt not found with id: 99",
  "path": "/api/prompts/99"
}
```

**Common HTTP Status Codes:**

| Code | Description                              |
|------|------------------------------------------|
| 200  | Success                                  |
| 201  | Created                                  |
| 204  | No Content (successful delete)           |
| 400  | Bad Request (validation error)           |
| 404  | Not Found                                |
| 409  | Conflict (duplicate resource)            |
| 500  | Internal Server Error                    |

---

## Rate Limiting

No rate limiting is applied by default. For production deployments, consider implementing rate limiting at the reverse proxy level.

## CORS

CORS is configured to allow requests from all origins in development mode. Adjust `application-prod.yml` for production settings.
