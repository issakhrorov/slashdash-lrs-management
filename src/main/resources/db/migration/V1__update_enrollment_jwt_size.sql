alter table if exists public.enrollment
    alter column jwt type varchar(500) using jwt::varchar(500);
