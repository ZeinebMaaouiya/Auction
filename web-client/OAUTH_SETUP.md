# OAuth2 Setup Guide

This application supports OAuth2 authentication via Google and GitHub.

## Setup Instructions

### Google OAuth2 Setup

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project or select an existing one
3. Enable the Google+ API
4. Go to "Credentials" → "Create Credentials" → "OAuth client ID"
5. Choose "Web application"
6. Add authorized redirect URI: `http://localhost:8080/login/oauth2/code/google`
7. Copy the Client ID and Client Secret

### GitHub OAuth2 Setup

1. Go to GitHub Settings → Developer settings → OAuth Apps
2. Click "New OAuth App"
3. Fill in:
   - Application name: Your app name
   - Homepage URL: `http://localhost:8080`
   - Authorization callback URL: `http://localhost:8080/login/oauth2/code/github`
4. Copy the Client ID and Client Secret

## Configuration

Set the following environment variables or update `application.properties`:

```bash
export GOOGLE_CLIENT_ID=your-google-client-id
export GOOGLE_CLIENT_SECRET=your-google-client-secret
export GITHUB_CLIENT_ID=your-github-client-id
export GITHUB_CLIENT_SECRET=your-github-client-secret
```

Or update `application.properties` directly (not recommended for production).

## How It Works

1. User clicks "Google" or "GitHub" button on login/register page
2. User is redirected to OAuth provider for authentication
3. After successful authentication, user is redirected back
4. OAuth2UserService extracts user info and creates/updates user via RMI
5. User session is established and user is redirected to home page

## Notes

- OAuth users are automatically registered if they don't exist
- OAuth users are stored in the same database as regular users
- The system integrates with the existing RMI auth service

