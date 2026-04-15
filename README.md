# Board Docker Setup

This project includes a MySQL container for local development.

## Start Docker

Run the database in the background:

```bash
docker compose up -d
```

To stop it:

```bash
docker compose down
```

To stop it and remove the persisted database volume:

```bash
docker compose down -v
```

## Database Details

- Container: `board-mysql`
- Image: `mysql:8.4`
- Host port: `13306`
- Database: `board`
- Root user: `root`
- Root password: `root`
- Application user: `board`
- Application password: `board`

## Connect from the Host

Connect as the application user:

```bash
mysql -h 127.0.0.1 -P 13306 -u board -pboard board
```

Connect as root:

```bash
mysql -h 127.0.0.1 -P 13306 -u root -proot
```

## Connect from Inside the Container

Connect as the application user:

```bash
docker exec -it board-mysql mysql -u board -pboard board
```

Connect as root:

```bash
docker exec -it board-mysql mysql -u root -proot
```

## Initialization

When the container starts for the first time, Docker runs the SQL scripts in `docker/mysql/init/`.

The current initialization script:

1. Creates the `board` database.
2. Creates the `board` user with password `board`.
3. Grants the user full access to the `board` database.
4. Grants `SELECT (User, Host)` on `mysql.user` to `board`.

If you change the initialization script after the volume has already been created, recreate the database volume to run the script again:

```bash
docker compose down -v
docker compose up -d
```
