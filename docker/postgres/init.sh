#!/bin/bash
set -e

create() {
    psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres -v user="$1" -v password="$2" -v database="$3" <<-'SQL'
	CREATE USER :"user" WITH PASSWORD :'password';
	CREATE DATABASE :"database" OWNER :"user";
	SQL
}

create schedule "$SCHEDULE_DB_PASSWORD" schedules
create employee "$EMPLOYEE_DB_PASSWORD" employees
create assignment "$ASSIGNMENT_DB_PASSWORD" assignments
create clocking "$CLOCKING_DB_PASSWORD" clockings
