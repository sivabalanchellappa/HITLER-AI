FROM node:20-slim AS build
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

FROM node:20-slim
WORKDIR /app
COPY package*.json ./
RUN npm install --omit=dev
COPY --from=build /app/dist ./dist
COPY server ./server
ENV NODE_ENV=production PORT=8080 AI_PROVIDER=vertex GOOGLE_CLOUD_PROJECT=gen-lang-client-0422625744 VERTEX_LOCATION=asia-south1
EXPOSE 8080
CMD ["node","server/index.js"]
