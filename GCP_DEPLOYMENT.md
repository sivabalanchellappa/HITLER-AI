## 3. Google Cloud / Cloud Run deployment

### One-time prerequisites

Use an account with permission to enable APIs, create service accounts, grant IAM roles, and deploy Cloud Run. Ensure billing is enabled on the project.

```bash
gcloud auth login
gcloud config set project gen-lang-client-0422625744
bash scripts/setup-gcp-iam.sh
```

The setup script enables Cloud Run, Cloud Build, Artifact Registry, Vertex AI, Secret Manager, Identity Toolkit and Firestore APIs. It creates the `hitler-ai-runtime` service account and grants Vertex AI User and Datastore User roles.

If the service account already exists, the create step is tolerated. Verify its IAM roles in IAM & Admin.

### Deploy

```bash
bash scripts/deploy-gcp.sh
```

This builds the container using Cloud Build and deploys the `hitler-ai` service to `asia-south1`, configured for Vertex AI. The service is publicly reachable at the HTTP layer because Firebase Authentication gates the workspace UI; protect any additional API routes before exposing privileged operations. Cloud Run uses its runtime service account and ADC to call Vertex AI—no API key is embedded in the container.

After deployment:
- Copy the Cloud Run URL.
- Add it to Firebase Authentication → Authorized domains (hostname only).
- Open the URL and test Google sign-in and email registration.
- Verify `/api/health` returns `{ "ok": true, ... }`.
- Send a test prompt and confirm the response is generated through Vertex AI.
- Check Cloud Run logs if Vertex AI returns permission, model availability, quota or region errors.

### Region/model availability

This configuration defaults to `asia-south1` and `gemini-2.5-flash`. If that model is unavailable for Vertex AI in the selected region/project, change `VERTEX_LOCATION` and/or `VERTEX_MODEL` to a currently supported combination for your Google Cloud project.

