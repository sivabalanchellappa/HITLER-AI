#!/usr/bin/env bash
set -euo pipefail
npm install
npm run build
firebase use gen-lang-client-0422625744
firebase deploy --only hosting:gen-lang-client-0422625744-ef71f
