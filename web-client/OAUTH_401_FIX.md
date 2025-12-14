# Fixing Google OAuth 401 Error

A 401 error with Google OAuth typically means one of the following:

## Common Causes

1. **Invalid or Missing OAuth Credentials** - The client ID or secret is incorrect or not set
2. **Redirect URI Mismatch** - The redirect URI in your app doesn't match what's configured in Google Cloud Console
3. **OAuth App Not Properly Configured** - The OAuth app in Google Cloud Console is missing required settings

## Step-by-Step Fix

### 1. Verify Your Google OAuth Credentials

Check if credentials are set:
```bash
echo $GOOGLE_CLIENT_ID
echo $GOOGLE_CLIENT_SECRET
```

If they're empty or show placeholder values, you need to set them.

### 2. Get Google OAuth Credentials

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Select or create a project
3. Enable **Google+ API** (or **Google Identity Services API**)
4. Go to **APIs & Services** → **Credentials**
5. Click **Create Credentials** → **OAuth client ID**
6. Choose **Web application**
7. **IMPORTANT**: Add these authorized redirect URIs:
   - `http://localhost:8080/login/oauth2/code/google`
   - `http://127.0.0.1:8080/login/oauth2/code/google`
8. Copy the **Client ID** and **Client Secret**

### 3. Set Environment Variables

```bash
export GOOGLE_CLIENT_ID=your-actual-client-id-here
export GOOGLE_CLIENT_SECRET=your-actual-client-secret-here
```

Then restart the web-client:
```bash
# Stop the current server
pkill -f "spring-boot:run"

# Restart with new environment variables
cd web-client
mvn spring-boot:run
```

### 4. Alternative: Update application.properties

If you prefer not to use environment variables, update `application.properties`:
```properties
spring.security.oauth2.client.registration.google.client-id=your-actual-client-id
spring.security.oauth2.client.registration.google.client-secret=your-actual-client-secret
```

**Note**: This is less secure and not recommended for production.

### 5. Verify Redirect URI

The redirect URI in your Google OAuth app must **exactly match**:
```
http://localhost:8080/login/oauth2/code/google
```

Make sure:
- No trailing slashes
- Exact match (case-sensitive for the domain part)
- Both `http://localhost:8080` and `http://127.0.0.1:8080` are added if you use both

### 6. Check Error Logs

After setting credentials and restarting, try Google login again. Check the console output for detailed error messages. The OAuth2FailureHandler will now log detailed error information.

## Testing

1. Make sure both servers are running:
   - Auth-server on port 2001
   - Web-client on port 8080

2. Navigate to: `http://localhost:8080/login`

3. Click the "Google" button

4. You should be redirected to Google's login page

5. After authentication, you'll be redirected back to the app

## Troubleshooting

- **401 Unauthorized**: Check credentials and redirect URI
- **Redirect URI mismatch**: Verify exact match in Google Cloud Console
- **Invalid client**: Make sure the OAuth app is enabled and API is enabled
- **Check logs**: Look at `/tmp/web-client.log` for detailed error messages

