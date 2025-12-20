#!/bin/bash

# OAuth Environment Variables Setup Script
# This script helps you set OAuth credentials as environment variables

echo "=========================================="
echo "OAuth Environment Variables Setup"
echo "=========================================="
echo ""

# Check if credentials are already set
if [ -n "$GOOGLE_CLIENT_ID" ] && [ -n "$GOOGLE_CLIENT_SECRET" ]; then
    echo "✓ Google OAuth credentials are already set"
else
    echo "⚠ Google OAuth credentials are NOT set"
fi

if [ -n "$GITHUB_CLIENT_ID" ] && [ -n "$GITHUB_CLIENT_SECRET" ]; then
    echo "✓ GitHub OAuth credentials are already set"
else
    echo "⚠ GitHub OAuth credentials are NOT set"
fi

echo ""
echo "To set OAuth credentials, run the following commands:"
echo ""
echo "# Google OAuth"
echo "export GOOGLE_CLIENT_ID='your-google-client-id'"
echo "export GOOGLE_CLIENT_SECRET='your-google-client-secret'"
echo ""
echo "# GitHub OAuth"
echo "export GITHUB_CLIENT_ID='your-github-client-id'"
echo "export GITHUB_CLIENT_SECRET='your-github-client-secret'"
echo ""
echo "Then start the application with:"
echo "cd web-client && mvn spring-boot:run"
echo ""
echo "=========================================="
echo "How to get OAuth credentials:"
echo "=========================================="
echo ""
echo "Google OAuth:"
echo "1. Go to: https://console.cloud.google.com/"
echo "2. Create/select a project"
echo "3. Enable Google+ API"
echo "4. Create OAuth 2.0 credentials (Web application)"
echo "5. Add redirect URI: http://localhost:8080/login/oauth2/code/google"
echo "6. Copy Client ID and Client Secret"
echo ""
echo "GitHub OAuth:"
echo "1. Go to: https://github.com/settings/developers"
echo "2. Click 'New OAuth App'"
echo "3. Set callback URL: http://localhost:8080/login/oauth2/code/github"
echo "4. Copy Client ID and generate Client Secret"
echo ""
echo "See OAUTH_SETUP_GUIDE.md for detailed instructions"
echo ""




