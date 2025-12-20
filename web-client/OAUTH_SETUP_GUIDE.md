# OAuth2 Setup Guide for Google and GitHub

## Error: "The OAuth client was not found"

This error occurs when OAuth credentials are not properly configured. Follow the steps below to set up OAuth for Google and GitHub.

---

## Google OAuth Setup

### Step 1: Create Google OAuth Credentials

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project or select an existing one
3. Enable the **Google+ API**:
   - Navigate to "APIs & Services" > "Library"
   - Search for "Google+ API" and enable it
4. Create OAuth 2.0 credentials:
   - Go to "APIs & Services" > "Credentials"
   - Click "Create Credentials" > "OAuth client ID"
   - Choose "Web application"
   - Add authorized redirect URIs:
     ```
     http://localhost:8080/login/oauth2/code/google
     ```
   - For production, also add:
     ```
     https://yourdomain.com/login/oauth2/code/google
     ```
5. Copy your **Client ID** and **Client Secret**

### Step 2: Configure in application.properties

Update `web-client/src/main/resources/application.properties`:

```properties
spring.security.oauth2.client.registration.google.client-id=YOUR_GOOGLE_CLIENT_ID_HERE
spring.security.oauth2.client.registration.google.client-secret=YOUR_GOOGLE_CLIENT_SECRET_HERE
```

Or set environment variables:

```bash
export GOOGLE_CLIENT_ID=your-client-id
export GOOGLE_CLIENT_SECRET=your-client-secret
```

---

## GitHub OAuth Setup

### Step 1: Create GitHub OAuth App

1. Go to your GitHub account settings
2. Navigate to "Developer settings" > "OAuth Apps"
3. Click "New OAuth App"
4. Fill in the form:
   - **Application name**: Your App Name (e.g., "Auction System")
   - **Homepage URL**: `http://localhost:8080` (or your production URL)
   - **Authorization callback URL**: 
     ```
     http://localhost:8080/login/oauth2/code/github
     ```
5. Click "Register application"
6. Copy your **Client ID** and generate a **Client Secret**

### Step 2: Configure in application.properties

Update `web-client/src/main/resources/application.properties`:

```properties
spring.security.oauth2.client.registration.github.client-id=YOUR_GITHUB_CLIENT_ID_HERE
spring.security.oauth2.client.registration.github.client-secret=YOUR_GITHUB_CLIENT_SECRET_HERE
```

Or set environment variables:

```bash
export GITHUB_CLIENT_ID=your-client-id
export GITHUB_CLIENT_SECRET=your-client-secret
```

---

## Quick Setup (Using Environment Variables)

Create a `.env` file or set environment variables before starting the application:

```bash
export GOOGLE_CLIENT_ID=your-google-client-id
export GOOGLE_CLIENT_SECRET=your-google-client-secret
export GITHUB_CLIENT_ID=your-github-client-id
export GITHUB_CLIENT_SECRET=your-github-client-secret
```

Then start the application:

```bash
mvn spring-boot:run
```

---

## Verification

After configuring credentials:

1. Restart the web-client application
2. Go to `/login` or `/register`
3. Click "Connect with Google" or "Connect with GitHub"
4. You should be redirected to the OAuth provider's login page

---

## Troubleshooting

### Error: "The OAuth client was not found"
- Check that credentials are correctly set (no typos)
- Ensure redirect URIs match exactly (including http vs https)
- Verify the OAuth app is enabled/active

### Error: "redirect_uri_mismatch"
- Ensure the redirect URI in your OAuth app matches exactly:
  - For Google: `http://localhost:8080/login/oauth2/code/google`
  - For GitHub: `http://localhost:8080/login/oauth2/code/github`

### OAuth buttons not showing
- Check that credentials are not set to placeholder values
- Verify the application.properties file is being loaded correctly

---

## Security Notes

⚠️ **Never commit OAuth credentials to version control!**

- Use environment variables for production
- Add `application.properties` to `.gitignore` if it contains secrets
- Use Spring profiles for different environments (dev, prod)




