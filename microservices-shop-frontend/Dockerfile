FROM node:22-alpine AS build
WORKDIR /app
COPY package*.json .
RUN npm install
COPY . .
RUN npm run build --configuration=production

FROM nginx:1.27-alpine
COPY --from=build /app/dist/microservices-shop-frontend/browser /usr/share/nginx/html
EXPOSE 80
ENTRYPOINT ["nginx", "-g", "daemon off;"]