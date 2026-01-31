FROM node:20-alpine

WORKDIR /app

# Install dependencies (cached)
COPY package*.json ./
RUN npm config set registry https://registry.npmmirror.com
RUN npm install

# Copy source (will be shadowed by volume in dev, but good for build)
COPY . .

# Expose Vite port
EXPOSE 80

# Default command for dev
CMD ["npm", "run", "dev", "--", "--host", "0.0.0.0", "--port", "80"]
