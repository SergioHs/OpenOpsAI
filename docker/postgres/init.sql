-- PostgreSQL 15 initialization script for OpenOps AI
-- Creates schema, enables pgvector, and sets up initial structure

-- Enable pgvector extension
CREATE EXTENSION IF NOT EXISTS vector;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Create schema
CREATE SCHEMA IF NOT EXISTS openops;

GRANT USAGE ON SCHEMA openops TO openops_user;
GRANT CREATE ON SCHEMA openops TO openops_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA openops GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO openops_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA openops GRANT USAGE, SELECT ON SEQUENCES TO openops_user;

-- Set search_path
SET search_path TO openops, public;
