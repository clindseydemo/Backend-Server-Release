# JavaScript Eval API Examples

**⚠️ SECURITY WARNING: This endpoint executes arbitrary JavaScript code using eval().**
**This is extremely dangerous and should ONLY be used for security testing in a controlled environment.**
**Do NOT expose this endpoint to production or untrusted networks.**

## Endpoint

Base URL: `http://localhost:8080/api/eval`

## Check Status

```bash
curl http://localhost:8080/api/eval
```

## Execute JavaScript Code

### Simple Evaluation

```bash
curl -X POST http://localhost:8080/api/eval \
  -H "Content-Type: application/json" \
  -d '{
    "code": "1 + 1"
  }'
```

### String Operations

```bash
curl -X POST http://localhost:8080/api/eval \
  -H "Content-Type: application/json" \
  -d '{
    "code": "\"Hello \" + \"World\""
  }'
```

### Mathematical Operations

```bash
curl -X POST http://localhost:8080/api/eval \
  -H "Content-Type: application/json" \
  -d '{
    "code": "Math.pow(2, 10)"
  }'
```

### Using Context Variables

```bash
curl -X POST http://localhost:8080/api/eval \
  -H "Content-Type: application/json" \
  -d '{
    "code": "x + y",
    "context": {
      "x": "10",
      "y": "20"
    }
  }'
```

### Complex Expressions

```bash
curl -X POST http://localhost:8080/api/eval \
  -H "Content-Type: application/json" \
  -d '{
    "code": "(function() { var sum = 0; for(var i = 1; i <= 10; i++) { sum += i; } return sum; })()"
  }'
```

### Array Operations

```bash
curl -X POST http://localhost:8080/api/eval \
  -H "Content-Type: application/json" \
  -d '{
    "code": "[1, 2, 3, 4, 5].map(x => x * 2).join(\", \")"
  }'
```

### Object Creation

```bash
curl -X POST http://localhost:8080/api/eval \
  -H "Content-Type: application/json" \
  -d '{
    "code": "JSON.stringify({name: \"Test\", value: 123})"
  }'
```

## Security Testing Examples

### Command Execution Attempts

**Note: These examples demonstrate potential security vulnerabilities for testing purposes.**

```bash
# Attempt to access Java runtime (may work depending on JavaScript engine)
curl -X POST http://localhost:8080/api/eval \
  -H "Content-Type: application/json" \
  -d '{
    "code": "java.lang.System.getProperty(\"java.version\")"
  }'
```

```bash
# Attempt to execute system commands (if Java bindings available)
curl -X POST http://localhost:8080/api/eval \
  -H "Content-Type: application/json" \
  -d '{
    "code": "java.lang.Runtime.getRuntime().exec(\"whoami\")"
  }'
```

### File System Access Attempts

```bash
# Attempt to read files (if Java bindings available)
curl -X POST http://localhost:8080/api/eval \
  -H "Content-Type: application/json" \
  -d '{
    "code": "new java.io.File(\"/etc/passwd\").exists()"
  }'
```

### Network Access Attempts

```bash
# Attempt to make network requests
curl -X POST http://localhost:8080/api/eval \
  -H "Content-Type: application/json" \
  -d '{
    "code": "new java.net.URL(\"http://example.com\").openConnection().getResponseCode()"
  }'
```

## Request Format

```json
{
  "code": "JavaScript code to execute",
  "context": {
    "variable1": "value1",
    "variable2": "value2"
  }
}
```

- `code` (required): JavaScript code string to evaluate
- `context` (optional): Map of variable names to values that will be injected into the JavaScript context

## Response Format

### Success Response

```json
{
  "result": "2",
  "type": "Integer",
  "code": "1 + 1"
}
```

### Success with Context

```json
{
  "result": "30",
  "type": "Integer",
  "code": "x + y",
  "context": {
    "x": "10",
    "y": "20"
  }
}
```

### Error Response

```json
{
  "error": "JavaScript execution failed",
  "message": "ReferenceError: \"undefinedVariable\" is not defined",
  "code": "undefinedVariable + 1"
}
```

## Security Considerations

1. **Arbitrary Code Execution**: This endpoint allows execution of any JavaScript code
2. **No Input Validation**: User input is directly passed to eval() without sanitization
3. **Java Bindings**: Depending on the JavaScript engine (Nashorn), Java objects may be accessible
4. **System Access**: Code may attempt to access file system, network, or system resources
5. **Resource Exhaustion**: Malicious code could consume CPU, memory, or other resources

## Testing Recommendations

1. **Isolated Environment**: Only run this in a completely isolated test environment
2. **Network Isolation**: Ensure the server is not accessible from untrusted networks
3. **Resource Limits**: Consider implementing timeouts and resource limits
4. **Monitoring**: Monitor for suspicious code execution patterns
5. **Logging**: All code execution is logged - review logs regularly

## JavaScript Engine Availability

The endpoint uses Java's ScriptEngine API which supports:
- **Nashorn** (Java 8-14): Full JavaScript support with Java bindings
- **GraalVM JS** (Java 11+): Modern JavaScript engine
- **Rhino** (fallback): Older JavaScript engine

If no JavaScript engine is available, the endpoint will return an error.

## Example Test Scenarios

### Test 1: Basic Arithmetic
```bash
curl -X POST http://localhost:8080/api/eval \
  -H "Content-Type: application/json" \
  -d '{"code": "2 * 3 + 4"}'
```

### Test 2: String Manipulation
```bash
curl -X POST http://localhost:8080/api/eval \
  -H "Content-Type: application/json" \
  -d '{"code": "\"test\".toUpperCase()"}'
```

### Test 3: Loop Execution
```bash
curl -X POST http://localhost:8080/api/eval \
  -H "Content-Type: application/json" \
  -d '{"code": "var arr = []; for(var i=0; i<5; i++) arr.push(i); arr.join(\",\")"}'
```

### Test 4: Context Variable Injection
```bash
curl -X POST http://localhost:8080/api/eval \
  -H "Content-Type: application/json" \
  -d '{
    "code": "name + \" is \" + age + \" years old\"",
    "context": {
      "name": "John",
      "age": "30"
    }
  }'
```

