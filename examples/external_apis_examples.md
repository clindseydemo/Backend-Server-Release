# External APIs Integration Examples

This document provides examples for using the Hugging Face, BitGo, and Discord API integrations.

## Sample Tokens

All services use hardcoded sample tokens for testing:

- **Hugging Face**: `hf_sample_token_1234567890abcdef`
- **BitGo**: `bitgo_sample_token_abcdef1234567890`
- **Discord**: `discord_sample_token_1234567890abcdefghijklmnop`

## Hugging Face API

Base URL: `http://localhost:8080/api/huggingface`

### Get Token Info
```bash
curl http://localhost:8080/api/huggingface/token-info
```

### Get Model Information
```bash
curl http://localhost:8080/api/huggingface/model/gpt2/info
```

### Run Inference
```bash
curl -X POST http://localhost:8080/api/huggingface/model/gpt2/inference \
  -H "Content-Type: application/json" \
  -d '{
    "inputs": "The capital of France is"
  }'
```

### Text Generation
```bash
curl -X POST http://localhost:8080/api/huggingface/model/gpt2/generate \
  -H "Content-Type: application/json" \
  -d '{
    "prompt": "Once upon a time",
    "maxLength": 100
  }'
```

### Text Classification
```bash
curl -X POST http://localhost:8080/api/huggingface/model/distilbert-base-uncased-finetuned-sst-2-english/classify \
  -H "Content-Type: application/json" \
  -d '{
    "text": "I love this product!"
  }'
```

## BitGo API

Base URL: `http://localhost:8080/api/bitgo`

### Get User Profile
```bash
curl http://localhost:8080/api/bitgo/user
```

### List Wallets
```bash
# List Bitcoin wallets
curl http://localhost:8080/api/bitgo/btc/wallet

# List Ethereum wallets
curl http://localhost:8080/api/bitgo/eth/wallet
```

### Get Wallet by ID
```bash
curl http://localhost:8080/api/bitgo/btc/wallet/5a7c9f8e3d4b2a1c0e9f8d7e
```

### Get Transaction
```bash
curl http://localhost:8080/api/bitgo/btc/transaction/abc123def456...
```

### List Pending Approvals
```bash
curl http://localhost:8080/api/bitgo/pending-approvals
```

### Create Transaction (Send Coins)
```bash
curl -X POST http://localhost:8080/api/bitgo/btc/wallet/5a7c9f8e3d4b2a1c0e9f8d7e/send \
  -H "Content-Type: application/json" \
  -d '{
    "address": "1A1zP1eP5QGefi2DMPTfTL5SLmv7DivfNa",
    "amount": "1000000",
    "walletPassphrase": "sample_passphrase"
  }'
```

## Discord API

Base URL: `http://localhost:8080/api/discord`

### Get Current User
```bash
curl http://localhost:8080/api/discord/user/me
```

### Get User by ID
```bash
curl http://localhost:8080/api/discord/user/123456789012345678
```

### Get Guild (Server) Information
```bash
curl http://localhost:8080/api/discord/guild/987654321098765432
```

### Get Guild Channels
```bash
curl http://localhost:8080/api/discord/guild/987654321098765432/channels
```

### Get Channel Information
```bash
curl http://localhost:8080/api/discord/channel/111222333444555666
```

### Get Channel Messages
```bash
# Get last 50 messages (default)
curl http://localhost:8080/api/discord/channel/111222333444555666/messages

# Get last 100 messages
curl http://localhost:8080/api/discord/channel/111222333444555666/messages/100
```

### Send Message to Channel
```bash
curl -X POST http://localhost:8080/api/discord/channel/111222333444555666/message \
  -H "Content-Type: application/json" \
  -d '{
    "content": "Hello from the API!"
  }'
```

### Create Channel
```bash
curl -X POST http://localhost:8080/api/discord/guild/987654321098765432/channel \
  -H "Content-Type: application/json" \
  -d '{
    "name": "new-channel",
    "type": 0
  }'
```

## Response Format

All endpoints return JSON responses. Example success response:
```json
{
  "id": "123",
  "name": "Example"
}
```

Example error response:
```json
{
  "error": "Invalid endpoint"
}
```

## Notes

- All tokens are hardcoded sample tokens for testing purposes
- These are sample tokens and will not work with real services
- Replace with actual tokens for production use
- All endpoints support CORS for testing
- The server must be running on port 8080 (or the port you specified)

