package main

import (
	"github.com/uallace-macedo/ziplink/apps/ziplink-gateway/internal/infra/server"
)

func main() {
	server.Build().Start()
}
