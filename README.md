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

