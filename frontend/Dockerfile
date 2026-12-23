FROM caddy:2-alpine
RUN adduser -S -H app
COPY Caddyfile /etc/caddy/Caddyfile
COPY html /srv
USER app
EXPOSE 8080
