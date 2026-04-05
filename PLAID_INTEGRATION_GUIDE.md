# Plaid Integration Setup Guide

## Overview
Your SingleWallet application now includes full integration with Plaid's sandbox environment, allowing you to connect real bank accounts in sandbox mode and fetch real-time account data.

## 🚀 Getting Started

### 1. Create a Plaid Account
1. Go to [Plaid Dashboard](https://dashboard.plaid.com/signup)
2. Sign up for a free account
3. Navigate to **Team Settings > Keys**
4. Copy your **Client ID** and **Sandbox Secret**

### 2. Configure Your Application

#### Option A: Environment Variables (Recommended)
```bash
# Set environment variables
export PLAID_CLIENT_ID=your_client_id_here
export PLAID_SECRET=your_sandbox_secret_here
```

#### Option B: Update application.properties
Edit `src/main/resources/application.properties`:
```properties
plaid.client-id=your_client_id_here
plaid.secret=your_sandbox_secret_here
plaid.environment=sandbox
plaid.redirect-uri=http://localhost:8080/plaid/oauth-redirect
```

### 3. Install Dependencies
The Plaid Java SDK has been added to `pom.xml`. Run:
```bash
mvn clean install
```

### 4. Run Your Application
```bash
mvn spring-boot:run
```

## 📋 API Endpoints

### Health Check
```http
GET http://localhost:8080/api/plaid/health
```

### Create Link Token
```http
POST http://localhost:8080/api/plaid/create-link-token
Content-Type: application/json

{
  "username": "john_doe"
}
```

**Response:**
```json
{
  "linkToken": "link-sandbox-xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx",
  "message": "Link token created successfully"
}
```

### Exchange Public Token
After user completes Plaid Link flow on frontend:
```http
POST http://localhost:8080/api/plaid/exchange-public-token
Content-Type: application/json

{
  "publicToken": "public-sandbox-xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx",
  "username": "john_doe",
  "institutionId": "ins_109508",
  "institutionName": "Platypus Bank"
}
```

### Get User Accounts
```http
GET http://localhost:8080/api/plaid/accounts/john_doe
```

**Response:**
```json
{
  "username": "john_doe",
  "accounts": [
    {
      "accountId": "xxxxxxxxxxxxxxxxxxxx",
      "name": "Plaid Checking",
      "officialName": "Plaid Gold Standard 0% Interest Checking",
      "type": "depository",
      "subtype": "checking",
      "currentBalance": 100.00,
      "availableBalance": 100.00,
      "institutionName": "Platypus Bank",
      "itemId": "xxxxxxxxxxxxxxxxxxxx"
    }
  ],
  "totalAccounts": 1,
  "totalBalance": 100.00
}
```

### Get Linked Institutions
```http
GET http://localhost:8080/api/plaid/institutions/john_doe
```

### Remove Institution
```http
DELETE http://localhost:8080/api/plaid/remove-item/john_doe/{itemId}
```

## 🧪 Testing with Sandbox

### Sandbox Test Credentials
Use these credentials when testing in Plaid sandbox:

**For Success Flow:**
- Username: `user_good`
- Password: `pass_good`
- MFA Code: `1234` (if prompted)

**For Testing Errors:**
- Invalid Credentials: `user_bad` / `pass_bad`
- Account Locked: `user_locked` / `pass_good`

### Available Sandbox Institutions
- **Platypus Bank** (ins_109508) - Full featured test bank
- **Chase** (ins_56) - Real institution in sandbox
- **Bank of America** (ins_5) - Real institution in sandbox
- **Wells Fargo** (ins_4) - Real institution in sandbox

### Testing Flow

#### Step 1: Create Link Token
```bash
curl -X POST http://localhost:8080/api/plaid/create-link-token \
  -H "Content-Type: application/json" \
  -d '{"username": "john_doe"}'
```

#### Step 2: Use Link Token in Frontend
```javascript
// Frontend integration (React/Angular example)
const config = {
  token: linkToken,
  onSuccess: (public_token, metadata) => {
    // Send public_token to backend
    fetch('http://localhost:8080/api/plaid/exchange-public-token', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        publicToken: public_token,
        username: 'john_doe',
        institutionId: metadata.institution.institution_id,
        institutionName: metadata.institution.name
      })
    });
  }
};

const handler = PlaidLink.create(config);
handler.open();
```

#### Step 3: Fetch Accounts
```bash
curl http://localhost:8080/api/plaid/accounts/john_doe
```

## 🔐 Security Best Practices

1. **Never commit API keys** to version control
2. Use environment variables for production
3. Store access tokens securely in database (already encrypted)
4. Implement proper authentication before Plaid endpoints
5. Use HTTPS in production
6. Rotate API keys periodically

## 🗄️ Database Schema

A new table `plaid_items` has been created:
```sql
CREATE TABLE plaid_items (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    item_id VARCHAR(255) NOT NULL UNIQUE,
    access_token VARCHAR(255) NOT NULL,
    institution_id VARCHAR(255) NOT NULL,
    institution_name VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    is_active BOOLEAN DEFAULT true
);
```

## 🔄 Integration with Mock Banks

You can now combine Plaid real data with your mock bank services:

```java
// Example: Aggregate both Plaid and mock accounts
List<BankAccountDto> mockAccounts = mockWellsFargoService.getAccountsByUsername(username);
List<PlaidAccountDto> plaidAccounts = plaidService.getAccountsForUser(username);

// Combine for unified wallet view
```

## 📚 Additional Resources

- [Plaid Documentation](https://plaid.com/docs/)
- [Plaid Sandbox Guide](https://plaid.com/docs/sandbox/)
- [API Reference](https://plaid.com/docs/api/)
- [Error Codes](https://plaid.com/docs/errors/)

## 🐛 Troubleshooting

### "Failed to create link token"
- Verify your Client ID and Secret are correct
- Check that you're using sandbox credentials
- Ensure user exists in your database

### "This bank account is already linked"
- The same Plaid item cannot be linked twice
- Remove the existing item first, or use a different account

### "Failed to exchange public token"
- Public tokens expire after 30 minutes
- Ensure the token hasn't been used already
- Verify network connectivity

## 🎯 Next Steps

1. **Frontend Integration**: Implement Plaid Link UI component
2. **Webhook Support**: Add webhook endpoint for real-time updates
3. **Transaction Sync**: Extend to fetch transaction history
4. **Production Setup**: Upgrade to Plaid production when ready

## 📞 Support

For Plaid-specific issues:
- [Plaid Support](https://dashboard.plaid.com/support)
- [Plaid Community](https://github.com/plaid)

For application issues:
- Check application logs
- Verify database connectivity
- Review API error responses
