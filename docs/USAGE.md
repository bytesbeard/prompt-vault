# Usage Guide

This guide explains how to use Prompt Vault effectively.

## Core Concepts

### Prompts

Prompts are the core entity in Prompt Vault. Each prompt contains:

- **Title**: A descriptive name for the prompt
- **Content**: The actual prompt text, optionally with variables
- **Description**: Additional context about the prompt's purpose
- **Tags**: Categories for organization

### Variables

Prompts can contain placeholder variables using the `{{variable_name}}` syntax:

```
You are a {{role}} assistant. Please help with {{task}}.
```

When copying a prompt, you can substitute these variables with actual values.

### Tags

Tags provide hierarchical organization:

```
Development
├── Python
├── JavaScript
└── Java

Writing
├── Blog Posts
└── Technical Docs
```

### Versioning

Every change to a prompt creates a new version, allowing you to:

- View the complete history of changes
- Compare different versions (diff view)
- Rollback to any previous version

## Web Interface

### Dashboard

The home page shows:

- Total prompt count
- Recently modified prompts
- Tag cloud with prompt counts
- Quick search

### Searching Prompts

The search bar supports:

- **Title search**: Matches prompt titles
- **Content search**: Searches within prompt content
- **Fuzzy matching**: Finds similar terms

Search is powered by HTMX for instant results without page reload.

### Creating a Prompt

1. Click "New Prompt" in the navigation
2. Enter a descriptive title
3. Write your prompt content (use `{{var}}` for variables)
4. Add an optional description
5. Select relevant tags
6. Click "Save"

### Editing Prompts

1. Navigate to the prompt
2. Click "Edit"
3. Make your changes
4. Optionally add a change note
5. Click "Save"

A new version is automatically created.

### Viewing History

1. Open a prompt
2. Click "History" tab
3. View all versions with timestamps
4. Click "Compare" to see differences
5. Click "Rollback" to restore a previous version

### Using Quick Copy

1. Open a prompt
2. Click "Copy" button
3. If variables exist, fill in the substitution form
4. The processed prompt is copied to clipboard

## Keyboard Shortcuts

| Shortcut     | Action              |
|--------------|---------------------|
| `/`          | Focus search        |
| `n`          | New prompt          |
| `e`          | Edit current prompt |
| `Escape`     | Close modal         |

## Tips and Best Practices

### Writing Effective Prompts

1. **Be specific**: Include context and constraints
2. **Use variables**: Make prompts reusable
3. **Add examples**: Show expected input/output
4. **Version often**: Don't be afraid to iterate

### Organizing with Tags

1. Use hierarchical tags (parent → child)
2. Create tags for:
   - Use case (coding, writing, analysis)
   - AI model (gpt-4, claude, local)
   - Project or client
3. Limit to 3-5 tags per prompt

### Template Patterns

**System Prompt Template:**
```
You are a {{role}} with expertise in {{domain}}.

Your task is to {{primary_task}}.

Guidelines:
- {{guideline_1}}
- {{guideline_2}}

Output format: {{format}}
```

**Chain-of-Thought Template:**
```
Analyze {{topic}} step by step:

1. First, consider {{aspect_1}}
2. Then, evaluate {{aspect_2}}
3. Finally, synthesize your findings

Provide your analysis in {{format}} format.
```

## Integration Examples

### cURL

```bash
# Get all prompts
curl http://localhost:8080/api/prompts

# Get specific prompt with substitution
curl -X POST http://localhost:8080/api/prompts/1/substitute \
  -H "Content-Type: application/json" \
  -d '{"variables": {"role": "Python developer"}}'
```

### Python

```python
import requests

base_url = "http://localhost:8080/api"

# Fetch a prompt
response = requests.get(f"{base_url}/prompts/1")
prompt = response.json()

# Substitute variables
substituted = requests.post(
    f"{base_url}/prompts/1/substitute",
    json={"variables": {"task": "review code"}}
).json()

print(substituted["substitutedContent"])
```

### JavaScript

```javascript
const baseUrl = 'http://localhost:8080/api';

// Fetch prompts
const prompts = await fetch(`${baseUrl}/prompts`)
  .then(r => r.json());

// Substitute and copy
const result = await fetch(`${baseUrl}/prompts/1/substitute`, {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({
    variables: { code: myCode }
  })
}).then(r => r.json());

await navigator.clipboard.writeText(result.substitutedContent);
```
