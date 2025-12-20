#!/bin/bash

# Start web-client with OAuth environment variables
# Usage: ./start-with-oauth.sh

cd "$(dirname "$0")"

# Check if OAuth credentials are set
if [ -z "$GOOGLE_CLIENT_ID" ] || [ -z "$GOOGLE_CLIENT_SECRET" ]; then
    echo "⚠ WARNING: Google OAuth credentials are not set!"
    echo "   Set them with:"
    echo "   export GOOGLE_CLIENT_ID='your-client-id'"
    echo "   export GOOGLE_CLIENT_SECRET='your-client-secret'"
    echo ""
fi

if [ -z "$GITHUB_CLIENT_ID" ] || [ -z "$GITHUB_CLIENT_SECRET" ]; then
    echo "⚠ WARNING: GitHub OAuth credentials are not set!"
    echo "   Set them with:"
    echo "   export GITHUB_CLIENT_ID='your-client-id'"
    echo "   export GITHUB_CLIENT_SECRET='your-client-secret'"
    echo ""
fi

# Set Java home if not set
if [ -z "$JAVA_HOME" ]; then
    export JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-21.jdk/Contents/Home
fi

echo "Starting web-client with OAuth configuration..."
echo "Google OAuth: $([ -n "$GOOGLE_CLIENT_ID" ] && echo '✓ Configured' || echo '✗ Not configured')"
echo "GitHub OAuth: $([ -n "$GITHUB_CLIENT_ID" ] && echo '✓ Configured' || echo '✗ Not configured')"
echo ""

mvn spring-boot:run




