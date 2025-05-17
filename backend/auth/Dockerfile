FROM golang:1.23.0-alpine3.18

WORKDIR /app

COPY go.mod ./
COPY go.sum ./
RUN go mod download

COPY . .

RUN go build -o auth ./cmd/main.go

EXPOSE 50051

CMD ["./auth"]