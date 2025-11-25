**🔐 OTP System**

6-digit numeric OTP

OTP expires after 5 minutes

Maximum 3 invalid attempts allowed

After 3 failed attempts → user is blocked for 10 minutes

**🧑‍🤝‍🧑 User Model**

Users are auto-created when OTP is requested

A user has:

identifier (email or phone)

email

phone

verified flag

**🔑 Session Token**

A mock session token is generated after OTP verification

Token format: UUID v4

Stored in memory (ConcurrentHashMap)

Used for /auth/me endpoint authentication

OPERATION

1. **Request OTP**

   - Endpoint: `POST /auth/request-otp`
   - Request Body:
   - {
     "identifier": "raghavendragk13@gmail.com",
     "type": "EMAIL"
     }
   - Response:
   - {
     "message": "OTP sent to your identifier"
     }

2. **Verify OTP**

   - Endpoint: `POST /auth/verify-otp`
   - Request Body:
     - {
       "identifier": "9876543210",
       "otp": "123456"
       }
     - Response (Success):
       - {
         "message": "OTP verified successfully",
         "token": "generated-session-token"
         }
     - Response (Failure):
       - {
         "message": "Invalid OTP. You have X attempts left."
         }
3.* **Get User Info**

   - Endpoint: `GET /auth/me`
   - Headers:
     - Authorization: Bearer <session-token>
   - Response:
     - {
     - "id":"user-id",
     - "email":"user-email",
     - "phone":"user-phone",
     }
