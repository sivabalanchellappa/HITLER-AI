#!/usr/bin/env bash
set -euo pipefail
PROJECT_ID="gen-lang-client-0422625744"
REGION="asia-south1"
gcloud config set project "$PROJECT_ID"
gcloud run deploy hitler-ai --source . --region "$REGION" --allow-unauthenticated --set-env-vars "NODE_ENV=production,AI_PROVIDER=vertex,GOOGLE_CLOUD_PROJECT=$PROJECT_ID,VERTEX_LOCATION=$REGION,VERTEX_MODEL=gemini-2.5-flash" --service-account "hitler-ai-runtime@$PROJECT_ID.iam.gserviceaccount.com"
