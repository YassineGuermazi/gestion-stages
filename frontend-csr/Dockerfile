# ==============================================================================
# Stage 1: Build Angular 19 CSR application (production configuration)
# ==============================================================================
FROM node:22-alpine AS build
WORKDIR /app

COPY package.json ./
RUN npm install --no-audit --no-fund

COPY . .
RUN npm run build:prod

# ==============================================================================
# Stage 2: Serve static SPA with Nginx Alpine + reverse-proxy /api/ -> backend
# ==============================================================================
FROM nginx:1.27-alpine AS runtime

RUN rm -f /etc/nginx/conf.d/default.conf
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/gestion-stages-csr/browser /usr/share/nginx/html

EXPOSE 80

HEALTHCHECK --interval=15s --timeout=5s --start-period=10s --retries=3 \
    CMD wget -qO- http://127.0.0.1/nginx-health | grep -q "ok" || exit 1

CMD ["nginx", "-g", "daemon off;"]
