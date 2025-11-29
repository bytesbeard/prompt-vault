# Deployment Guide

This guide covers deploying Prompt Vault in various environments.

## Quick Start with Docker Compose

The easiest way to deploy Prompt Vault:

```bash
# Clone the repository
git clone https://github.com/your-org/prompt-vault.git
cd prompt-vault

# Start the application
docker-compose up -d

# View logs
docker-compose logs -f
```

The application will be available at `http://localhost:8080`.

## Configuration

### Environment Variables

| Variable              | Default       | Description                     |
|-----------------------|---------------|---------------------------------|
| SPRING_PROFILES_ACTIVE| prod          | Active Spring profile           |
| SERVER_PORT           | 8080          | Application port                |
| DATABASE_PATH         | /data/prompts.db | SQLite database path         |

### Volume Mounts

The `docker-compose.yml` configures a volume for data persistence:

```yaml
volumes:
  - prompt-data:/data
```

For custom location:

```yaml
volumes:
  - /your/custom/path:/data
```

## Production Deployment

### Behind a Reverse Proxy (Nginx)

```nginx
server {
    listen 80;
    server_name prompts.example.com;
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl http2;
    server_name prompts.example.com;

    ssl_certificate /etc/letsencrypt/live/prompts.example.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/prompts.example.com/privkey.pem;

    location / {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

### With Traefik

Add labels to `docker-compose.yml`:

```yaml
services:
  prompt-vault:
    labels:
      - "traefik.enable=true"
      - "traefik.http.routers.prompt-vault.rule=Host(`prompts.example.com`)"
      - "traefik.http.routers.prompt-vault.tls.certresolver=letsencrypt"
```

## Backup and Restore

### Backup

The SQLite database is stored at `/data/prompts.db` inside the container.

```bash
# Create backup
docker-compose exec prompt-vault cp /data/prompts.db /data/prompts-backup-$(date +%Y%m%d).db

# Or copy to host
docker cp prompt-vault:/data/prompts.db ./backup/prompts-$(date +%Y%m%d).db
```

### Restore

```bash
# Stop the application
docker-compose down

# Replace the database
docker cp ./backup/prompts-backup.db prompt-vault:/data/prompts.db

# Restart
docker-compose up -d
```

## Updating

```bash
# Pull latest changes
git pull origin main

# Rebuild and restart
docker-compose down
docker-compose build --no-cache
docker-compose up -d
```

## Health Check

The application exposes a health endpoint:

```bash
curl http://localhost:8080/actuator/health
```

Expected response:

```json
{
  "status": "UP"
}
```

## Troubleshooting

### Application Won't Start

1. Check logs: `docker-compose logs prompt-vault`
2. Verify port 8080 is available: `lsof -i :8080`
3. Check disk space for SQLite: `df -h`

### Database Errors

1. Ensure volume has write permissions
2. Check SQLite file integrity: `sqlite3 /data/prompts.db "PRAGMA integrity_check;"`

### Performance Issues

1. Consider adding indexes for large datasets
2. Monitor with: `docker stats prompt-vault`
