-- Insert test configuration data
INSERT INTO config_properties (application, profile, label, "key", value) 
VALUES 
    ('masaratx-gateway', 'default', 'master', 'server.port', '8080'),
    ('masaratx-auth', 'default', 'master', 'server.port', '8081')
ON CONFLICT (application, profile, label, "key") DO NOTHING;

