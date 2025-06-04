FROM golang:1.24.2

WORKDIR /app

COPY go.mod ./
COPY go.sum ./
RUN go mod download

COPY . .

RUN apt-get update && apt-get install -y protobuf-compiler
RUN go install google.golang.org/protobuf/cmd/protoc-gen-go@latest
RUN go install google.golang.org/grpc/cmd/protoc-gen-go-grpc@latest
RUN protoc --go_out=api --go_opt=paths=source_relative \
           --go-grpc_out=api --go-grpc_opt=paths=source_relative \
           ./api/service.proto
RUN go build -o auth ./cmd/main.go

EXPOSE 50051

CMD ["./auth"]