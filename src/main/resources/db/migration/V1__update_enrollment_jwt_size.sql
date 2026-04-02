alter table public.enrollment
    alter column jwt type varchar(500) using jwt::varchar(500);