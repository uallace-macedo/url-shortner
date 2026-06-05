package cache

import "context"

type silentLogger struct{}

func (s silentLogger) Printf(ctx context.Context, format string, v ...any) {}
