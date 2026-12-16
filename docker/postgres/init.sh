#!/bin/bash
set -e

create() {
    psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres <<-SQL
	CREATE USER $1 WITH PASSWORD '$2';
	CREATE DATABASE $3 OWNER $1;
	SQL
}

create schedule "$SCHEDULE_DB_PASSWORD" schedules
create employee "$EMPLOYEE_DB_PASSWORD" employees
create assignment "$ASSIGNMENT_DB_PASSWORD" assignments
create clocking "$CLOCKING_DB_PASSWORD" clockings
