FROM caddy:2-alpine
RUN adduser -S -H app
# Caddy saves its running settings here.
RUN mkdir -p /config/caddy && chown app /config/caddy
COPY Caddyfile /etc/caddy/Caddyfile
COPY html /srv
USER app
EXPOSE 8080
