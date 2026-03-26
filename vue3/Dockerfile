FROM node:16-alpine

WORKDIR /app

# 先复制 package.json，利用 Docker 缓存层
COPY package*.json ./

RUN npm install

# 复制其他文件
COPY . .

EXPOSE 8800

CMD ["npm", "run", "dev"]