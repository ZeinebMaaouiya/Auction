# Quick OAuth Setup - Environment Variables (Option 1)

## Step-by-Step Instructions

### Step 1: Get Your OAuth Credentials

#### Google OAuth:
1. Visit: https://console.cloud.google.com/
2. Create a new project or select existing
3. Go to "APIs & Services" > "Library"
4. Search and enable "Google+ API"
5. Go to "APIs & Services" > "Credentials"
6. Click "Create Credentials" > "OAuth client ID"
7. Choose "Web application"
8. Add authorized redirect URI: `http://localhost:8080/login/oauth2/code/google`
9. Copy the **Client ID** and **Client Secret**

#### GitHub OAuth:
1. Visit: https://github.com/settings/developers
2. Click "New OAuth App"
3. Fill in:
   - **Application name**: Auction System (or any name)
   - **Homepage URL**: `http://localhost:8080`
   - **Authorization callback URL**: `http://localhost:8080/login/oauth2/code/github`
4. Click "Register application"
5. Copy the **Client ID**
6. Click "Generate a new client secret" and copy the **Client Secret**

---

### Step 2: Set Environment Variables

Open your terminal and run these commands (replace with your actual credentials):

```bash
# Set Google OAuth credentials
export GOOGLE_CLIENT_ID='your-actual-google-client-id'
export GOOGLE_CLIENT_SECRET='your-actual-google-client-secret'

# Set GitHub OAuth credentials
export GITHUB_CLIENT_ID='your-actual-github-client-id'
export GITHUB_CLIENT_SECRET='your-actual-github-client-secret'

# Verify they're set
echo "Google Client ID: $GOOGLE_CLIENT_ID"
echo "GitHub Client ID: $GITHUB_CLIENT_ID"
```

---

### Step 3: Start the Application

**Important:** Keep the same terminal session where you set the environment variables!

```bash
cd web-client
export JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-21.jdk/Contents/Home
mvn spring-boot:run
```

---

### Step 4: Verify OAuth is Working

1. Check the application logs - you should see:
   ```
   ✓ Google OAuth: Configured
   ✓ GitHub OAuth: Configured
   ```

2. Go to http://localhost:8080/login
3. Click "Connect with Google" or "Connect with GitHub"
4. You should be redirected to the OAuth provider's login page

---

## Alternative: Create a Setup Script

You can create a file `oauth-credentials.sh` with your credentials:

```bash
#!/bin/bash
export GOOGLE_CLIENT_ID='your-google-client-id'
export GOOGLE_CLIENT_SECRET='your-google-client-secret'
export GITHUB_CLIENT_ID='your-github-client-id'
export GITHUB_CLIENT_SECRET='your-github-client-secret'
export JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-21.jdk/Contents/Home
```

Then source it before starting:
```bash
source oauth-credentials.sh
cd web-client
mvn spring-boot:run
```

---

## Troubleshooting

### Error: "OAuth client was not found"
- Verify environment variables are set: `echo $GOOGLE_CLIENT_ID`
- Make sure you're using the same terminal session where you set them
- Restart the application after setting variables

### Error: "redirect_uri_mismatch"
- Verify redirect URIs match exactly:
  - Google: `http://localhost:8080/login/oauth2/code/google`
  - GitHub: `http://localhost:8080/login/oauth2/code/github`

### Environment variables not persisting
- Environment variables only last for the current terminal session
- To make them permanent, add to `~/.zshrc` or `~/.bash_profile`:
  ```bash
  export GOOGLE_CLIENT_ID='your-id'
  export GOOGLE_CLIENT_SECRET='your-secret'
  export GITHUB_CLIENT_ID='your-id'
  export GITHUB_CLIENT_SECRET='your-secret'
  ```

---

## Need Help?

See `OAUTH_SETUP_GUIDE.md` for more detailed instructions.




