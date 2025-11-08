package main

import (
    "context"
    "log"
    "net"
    "os"

    "github.com/elastic/go-elasticsearch/v8"
    redis "github.com/redis/go-redis/v9"
    "google.golang.org/grpc"

    pb "search" // when you generate from search.proto, adjust import
)

type server struct {
    pb.UnimplementedSearchServiceServer
    es  *elasticsearch.Client
    rdb *redis.Client
}

func (s *server) Query(ctx context.Context, req *pb.SearchRequest) (*pb.SearchResponse, error) {
    // hybrid search sketch:
    // 1) check redis cache for hot queries
    // 2) fallback to elasticsearch
    // code kept minimal for portfolio
    res := &pb.SearchResponse{}
    // fill res.Results here
    return res, nil
}

func main() {
    es, err := elasticsearch.NewDefaultClient()
    if err != nil {
        log.Fatalf("es: %v", err)
    }

    rdb := redis.NewClient(&redis.Options{
        Addr:     "localhost:6379",
        Password: "",
        DB:       1,
    })

    lis, err := net.Listen("tcp", ":50051")
    if err != nil {
        log.Fatalf("listen: %v", err)
    }

    s := grpc.NewServer()
    pb.RegisterSearchServiceServer(s, &server{es: es, rdb: rdb})

    log.Println("search service listening on :50051")
    if err := s.Serve(lis); err != nil {
        log.Printf("grpc error: %v", err)
        os.Exit(1)
    }
}
