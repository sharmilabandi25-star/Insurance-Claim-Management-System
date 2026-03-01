# POSTMAN API DOCUMENTATION - INSURANCE CLAIM MANAGEMENT SYSTEM

## BASE URL
```
API Gateway: http://localhost:8080
```

---

## 1. REGISTER USER

### Request
- **Method**: POST
- **URL**: `http://localhost:8080/auth/register`
- **Headers**: 
  ```
  Content-Type: application/json
  ```
- **Body** (raw JSON):
  ```json
  {
    "username": "customer1",
    "password": "password123",
    "role": "ROLE_CUSTOMER"
  }
  ```

### Sample Response (Success - 200 OK)
```json
{
  "message": "User registered successfully"
}
```

### Sample Response (Error - 400 Bad Request)
```json
{
  "error": "Username already exists"
}
```

### cURL Command
```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"customer1\",\"password\":\"password123\",\"role\":\"ROLE_CUSTOMER\"}"
```

---

## 2. LOGIN USER

### Request
- **Method**: POST
- **URL**: `http://localhost:8080/auth/login`
- **Headers**: 
  ```
  Content-Type: application/json
  ```
- **Body** (raw JSON):
  ```json
  {
    "username": "customer1",
    "password": "password123"
  }
  ```

### Sample Response (Success - 200 OK)
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJyb2xlIjoiUk9MRV9DVVNUT01FUiIsInN1YiI6ImN1c3RvbWVyMSIsImlhdCI6MTcwMDAwMDAwMCwiZXhwIjoxNzAwMDg2NDAwfQ.abcdefghijklmnopqrstuvwxyz1234567890",
  "username": "customer1",
  "role": "ROLE_CUSTOMER"
}
```

### Sample Response (Error - 401 Unauthorized)
```json
{
  "error": "Invalid username or password"
}
```

### cURL Command
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"customer1\",\"password\":\"password123\"}"
```

**IMPORTANT**: Copy the `token` value from the response. You'll need it for all subsequent requests!

---

## 3. SUBMIT CLAIM (Customer Only)

### Request
- **Method**: POST
- **URL**: `http://localhost:8080/claims/submit`
- **Headers**: 
  ```
  Content-Type: application/json
  Authorization: Bearer <YOUR_JWT_TOKEN>
  ```
- **Body** (raw JSON):
  ```json
  {
    "policyNumber": "POL12345",
    "amount": 5000.00,
    "reason": "Car accident - front bumper damage"
  }
  ```

### Sample Response (Success - 200 OK)
```json
{
  "id": 1,
  "policyNumber": "POL12345",
  "amount": 5000.0,
  "reason": "Car accident - front bumper damage",
  "status": "PENDING",
  "username": "customer1"
}
```

### Sample Response (Error - 403 Forbidden)
```json
{
  "error": "Access Denied"
}
```

### cURL Command
```bash
curl -X POST http://localhost:8080/claims/submit \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..." \
  -d "{\"policyNumber\":\"POL12345\",\"amount\":5000.00,\"reason\":\"Car accident - front bumper damage\"}"
```

---

## 4. VIEW ALL CLAIMS (Customer - Own Claims Only)

### Request
- **Method**: GET
- **URL**: `http://localhost:8080/claims/all`
- **Headers**: 
  ```
  Authorization: Bearer <YOUR_JWT_TOKEN>
  ```

### Sample Response (Success - 200 OK)
```json
[
  {
    "id": 1,
    "policyNumber": "POL12345",
    "amount": 5000.0,
    "reason": "Car accident - front bumper damage",
    "status": "PENDING",
    "username": "customer1"
  },
  {
    "id": 2,
    "policyNumber": "POL67890",
    "amount": 3000.0,
    "reason": "Medical claim",
    "status": "APPROVED",
    "username": "customer1"
  }
]
```

### Sample Response (Empty - 200 OK)
```json
[]
```

### cURL Command
```bash
curl -X GET http://localhost:8080/claims/all \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

---

## 5. GET CLAIM BY ID

### Request
- **Method**: GET
- **URL**: `http://localhost:8080/claims/{id}`
- **Example**: `http://localhost:8080/claims/1`
- **Headers**: 
  ```
  Authorization: Bearer <YOUR_JWT_TOKEN>
  ```

### Sample Response (Success - 200 OK)
```json
{
  "id": 1,
  "policyNumber": "POL12345",
  "amount": 5000.0,
  "reason": "Car accident - front bumper damage",
  "status": "PENDING",
  "username": "customer1"
}
```

### Sample Response (Error - 400 Bad Request)
```json
{
  "error": "Claim not found"
}
```

### cURL Command
```bash
curl -X GET http://localhost:8080/claims/1 \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

---

## 6. APPROVE CLAIM (Officer Only)

### Request
- **Method**: PUT
- **URL**: `http://localhost:8080/approve/{claimId}`
- **Example**: `http://localhost:8080/approve/1`
- **Headers**: 
  ```
  Authorization: Bearer <OFFICER_JWT_TOKEN>
  ```

### Sample Response (Success - 200 OK)
```json
{
  "message": "Claim approved successfully"
}
```

### Sample Response (Error - 403 Forbidden)
```json
{
  "error": "Access Denied"
}
```

### Sample Response (Error - 400 Bad Request)
```json
{
  "error": "Failed to approve claim: Claim not found"
}
```

### cURL Command
```bash
curl -X PUT http://localhost:8080/approve/1 \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

---

## 7. REJECT CLAIM (Officer Only)

### Request
- **Method**: PUT
- **URL**: `http://localhost:8080/approve/{claimId}/reject`
- **Example**: `http://localhost:8080/approve/1/reject`
- **Headers**: 
  ```
  Authorization: Bearer <OFFICER_JWT_TOKEN>
  ```

### Sample Response (Success - 200 OK)
```json
{
  "message": "Claim rejected successfully"
}
```

### Sample Response (Error - 403 Forbidden)
```json
{
  "error": "Access Denied"
}
```

### Sample Response (Error - 400 Bad Request)
```json
{
  "error": "Failed to reject claim: Claim not found"
}
```

### cURL Command
```bash
curl -X PUT http://localhost:8080/approve/1/reject \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

---

## COMPLETE WORKFLOW EXAMPLE

### Step 1: Register Customer
```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"john_doe\",\"password\":\"secure123\",\"role\":\"ROLE_CUSTOMER\"}"
```

### Step 2: Register Officer
```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"jane_officer\",\"password\":\"secure123\",\"role\":\"ROLE_OFFICER\"}"
```

### Step 3: Login as Customer
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"john_doe\",\"password\":\"secure123\"}"
```
**Response**: Copy the `token` value

### Step 4: Submit Claim
```bash
curl -X POST http://localhost:8080/claims/submit \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <CUSTOMER_TOKEN>" \
  -d "{\"policyNumber\":\"POL99999\",\"amount\":10000.00,\"reason\":\"House fire damage\"}"
```
**Response**: Note the `id` of the created claim

### Step 5: View Claims
```bash
curl -X GET http://localhost:8080/claims/all \
  -H "Authorization: Bearer <CUSTOMER_TOKEN>"
```

### Step 6: Login as Officer
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"jane_officer\",\"password\":\"secure123\"}"
```
**Response**: Copy the `token` value

### Step 7: Approve Claim
```bash
curl -X PUT http://localhost:8080/approve/1 \
  -H "Authorization: Bearer <OFFICER_TOKEN>"
```

---

## POSTMAN COLLECTION SETUP

### 1. Create Environment Variables
- `base_url`: `http://localhost:8080`
- `customer_token`: (Set after customer login)
- `officer_token`: (Set after officer login)

### 2. Use Variables in Requests
- URL: `{{base_url}}/auth/login`
- Authorization: `Bearer {{customer_token}}`

### 3. Auto-Save Token (Tests Tab)
After login request, add this script:
```javascript
var jsonData = pm.response.json();
pm.environment.set("customer_token", jsonData.token);
```

---

## ERROR CODES

| Status Code | Meaning |
|-------------|---------|
| 200 | Success |
| 400 | Bad Request (Invalid data) |
| 401 | Unauthorized (Invalid credentials) |
| 403 | Forbidden (Insufficient permissions) |
| 404 | Not Found |
| 500 | Internal Server Error |

---

## AUTHENTICATION FLOW

1. **Register**: Create user account
2. **Login**: Get JWT token
3. **Store Token**: Save in localStorage/Postman variable
4. **Use Token**: Include in Authorization header for all protected endpoints
5. **Token Format**: `Authorization: Bearer <token>`

---

## ROLE-BASED ACCESS

### ROLE_CUSTOMER Can:
- ✅ Register
- ✅ Login
- ✅ Submit claims
- ✅ View own claims
- ❌ Approve/Reject claims

### ROLE_OFFICER Can:
- ✅ Register
- ✅ Login
- ✅ View all claims
- ✅ Approve claims
- ✅ Reject claims
- ❌ Submit claims (not implemented for officers)

---

## JWT TOKEN STRUCTURE

### Header
```json
{
  "alg": "HS256"
}
```

### Payload
```json
{
  "role": "ROLE_CUSTOMER",
  "sub": "customer1",
  "iat": 1700000000,
  "exp": 1700086400
}
```

### Token Expiration
- Default: 24 hours (86400000 milliseconds)
- After expiration: User must login again

---

## TESTING TIPS

1. **Always login first** to get a valid token
2. **Copy the entire token** including all characters
3. **Include "Bearer "** prefix in Authorization header
4. **Check token expiration** if getting 401 errors
5. **Use correct role** for each operation
6. **Verify service is running** before testing

---

## SAMPLE POSTMAN COLLECTION JSON

```json
{
  "info": {
    "name": "Insurance Claim Management",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "Auth",
      "item": [
        {
          "name": "Register Customer",
          "request": {
            "method": "POST",
            "header": [
              {
                "key": "Content-Type",
                "value": "application/json"
              }
            ],
            "body": {
              "mode": "raw",
              "raw": "{\n  \"username\": \"customer1\",\n  \"password\": \"password123\",\n  \"role\": \"ROLE_CUSTOMER\"\n}"
            },
            "url": {
              "raw": "{{base_url}}/auth/register",
              "host": ["{{base_url}}"],
              "path": ["auth", "register"]
            }
          }
        },
        {
          "name": "Login",
          "request": {
            "method": "POST",
            "header": [
              {
                "key": "Content-Type",
                "value": "application/json"
              }
            ],
            "body": {
              "mode": "raw",
              "raw": "{\n  \"username\": \"customer1\",\n  \"password\": \"password123\"\n}"
            },
            "url": {
              "raw": "{{base_url}}/auth/login",
              "host": ["{{base_url}}"],
              "path": ["auth", "login"]
            }
          }
        }
      ]
    },
    {
      "name": "Claims",
      "item": [
        {
          "name": "Submit Claim",
          "request": {
            "method": "POST",
            "header": [
              {
                "key": "Content-Type",
                "value": "application/json"
              },
              {
                "key": "Authorization",
                "value": "Bearer {{customer_token}}"
              }
            ],
            "body": {
              "mode": "raw",
              "raw": "{\n  \"policyNumber\": \"POL12345\",\n  \"amount\": 5000.00,\n  \"reason\": \"Car accident\"\n}"
            },
            "url": {
              "raw": "{{base_url}}/claims/submit",
              "host": ["{{base_url}}"],
              "path": ["claims", "submit"]
            }
          }
        },
        {
          "name": "View Claims",
          "request": {
            "method": "GET",
            "header": [
              {
                "key": "Authorization",
                "value": "Bearer {{customer_token}}"
              }
            ],
            "url": {
              "raw": "{{base_url}}/claims/all",
              "host": ["{{base_url}}"],
              "path": ["claims", "all"]
            }
          }
        }
      ]
    },
    {
      "name": "Approval",
      "item": [
        {
          "name": "Approve Claim",
          "request": {
            "method": "PUT",
            "header": [
              {
                "key": "Authorization",
                "value": "Bearer {{officer_token}}"
              }
            ],
            "url": {
              "raw": "{{base_url}}/approve/1",
              "host": ["{{base_url}}"],
              "path": ["approve", "1"]
            }
          }
        },
        {
          "name": "Reject Claim",
          "request": {
            "method": "PUT",
            "header": [
              {
                "key": "Authorization",
                "value": "Bearer {{officer_token}}"
              }
            ],
            "url": {
              "raw": "{{base_url}}/approve/1/reject",
              "host": ["{{base_url}}"],
              "path": ["approve", "1", "reject"]
            }
          }
        }
      ]
    }
  ]
}
```

---

## QUICK REFERENCE

| Endpoint | Method | Role | Description |
|----------|--------|------|-------------|
| `/auth/register` | POST | Public | Register new user |
| `/auth/login` | POST | Public | Login and get JWT |
| `/claims/submit` | POST | Customer | Submit new claim |
| `/claims/all` | GET | Customer | View own claims |
| `/claims/{id}` | GET | Any | Get claim by ID |
| `/approve/{id}` | PUT | Officer | Approve claim |
| `/approve/{id}/reject` | PUT | Officer | Reject claim |

---

**All APIs are ready to test!** 🚀
