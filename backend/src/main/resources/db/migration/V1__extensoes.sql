-- V1: extensões do PostgreSQL usadas pelo AisleSmart (03-Modelo de dados, seção 7.1).
-- Regra do Flyway: um arquivo que já rodou nunca é editado; mudanças viram um arquivo novo (V2, V3...).

-- pgvector: guarda e compara os vetores (embeddings) do RAG.
CREATE EXTENSION IF NOT EXISTS vector;

-- unaccent: busca de produtos ignorando acentos, com unaccent(lower(...)) (04, C17).
CREATE EXTENSION IF NOT EXISTS unaccent;
