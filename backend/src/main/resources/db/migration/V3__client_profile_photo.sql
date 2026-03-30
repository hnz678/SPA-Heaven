set @schema_name = database();

set @add_cellphone = if(
    exists(select 1 from information_schema.columns where table_schema = @schema_name and table_name = 'clients' and column_name = 'cellphone'),
    'select 1',
    'alter table clients add column cellphone varchar(30) null'
);
prepare stmt from @add_cellphone;
execute stmt;
deallocate prepare stmt;

set @add_address = if(
    exists(select 1 from information_schema.columns where table_schema = @schema_name and table_name = 'clients' and column_name = 'address'),
    'select 1',
    'alter table clients add column address varchar(160) null'
);
prepare stmt from @add_address;
execute stmt;
deallocate prepare stmt;

set @add_apt_number = if(
    exists(select 1 from information_schema.columns where table_schema = @schema_name and table_name = 'clients' and column_name = 'apt_number'),
    'select 1',
    'alter table clients add column apt_number varchar(40) null'
);
prepare stmt from @add_apt_number;
execute stmt;
deallocate prepare stmt;

set @add_city = if(
    exists(select 1 from information_schema.columns where table_schema = @schema_name and table_name = 'clients' and column_name = 'city'),
    'select 1',
    'alter table clients add column city varchar(80) null'
);
prepare stmt from @add_city;
execute stmt;
deallocate prepare stmt;

set @add_state = if(
    exists(select 1 from information_schema.columns where table_schema = @schema_name and table_name = 'clients' and column_name = 'state'),
    'select 1',
    'alter table clients add column state varchar(80) null'
);
prepare stmt from @add_state;
execute stmt;
deallocate prepare stmt;

set @add_country = if(
    exists(select 1 from information_schema.columns where table_schema = @schema_name and table_name = 'clients' and column_name = 'country'),
    'select 1',
    'alter table clients add column country varchar(80) null'
);
prepare stmt from @add_country;
execute stmt;
deallocate prepare stmt;

set @add_photo_url = if(
    exists(select 1 from information_schema.columns where table_schema = @schema_name and table_name = 'clients' and column_name = 'photo_url'),
    'select 1',
    'alter table clients add column photo_url varchar(500) null'
);
prepare stmt from @add_photo_url;
execute stmt;
deallocate prepare stmt;

set @add_photo_content_type = if(
    exists(select 1 from information_schema.columns where table_schema = @schema_name and table_name = 'clients' and column_name = 'photo_content_type'),
    'select 1',
    'alter table clients add column photo_content_type varchar(50) null'
);
prepare stmt from @add_photo_content_type;
execute stmt;
deallocate prepare stmt;

set @add_photo_data = if(
    exists(select 1 from information_schema.columns where table_schema = @schema_name and table_name = 'clients' and column_name = 'photo_data'),
    'select 1',
    'alter table clients add column photo_data longblob null'
);
prepare stmt from @add_photo_data;
execute stmt;
deallocate prepare stmt;

set @add_photo_updated_at = if(
    exists(select 1 from information_schema.columns where table_schema = @schema_name and table_name = 'clients' and column_name = 'photo_updated_at'),
    'select 1',
    'alter table clients add column photo_updated_at datetime null'
);
prepare stmt from @add_photo_updated_at;
execute stmt;
deallocate prepare stmt;
