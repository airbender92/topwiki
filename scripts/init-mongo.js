// MongoDB initialization script
// Runs on first container startup via docker-entrypoint-initdb.d

db = db.getSiblingDB('topwiki_iam');

// Create collections
db.createCollection('users');
db.createCollection('roles');
db.createCollection('token_blacklist');

// Create indexes for users
db.users.createIndex({ username: 1 }, { unique: true });
db.users.createIndex({ email: 1 }, { unique: true });
db.users.createIndex({ status: 1 });
db.users.createIndex({ roleIds: 1 });

// Create indexes for roles
db.roles.createIndex({ code: 1 }, { unique: true });

// Create indexes for token_blacklist
db.token_blacklist.createIndex({ jti: 1 }, { unique: true });
db.token_blacklist.createIndex({ expireAt: 1 }, { expireAfterSeconds: 0 });
db.token_blacklist.createIndex({ userId: 1 });

// Seed default roles
db.roles.insertMany([
  {
    code: 'SUPER_ADMIN',
    name: 'Super Administrator',
    description: 'Full system access',
    permissionIds: [],
    isSystem: true,
    createdAt: new Date(),
    updatedAt: new Date()
  },
  {
    code: 'ADMIN',
    name: 'Administrator',
    description: 'System management access',
    permissionIds: [],
    isSystem: true,
    createdAt: new Date(),
    updatedAt: new Date()
  },
  {
    code: 'USER',
    name: 'User',
    description: 'Default user role',
    permissionIds: [],
    isSystem: true,
    createdAt: new Date(),
    updatedAt: new Date()
  }
]);

// Seed super admin user
// Password: admin123 (BCrypt hash)
var superAdminRole = db.roles.findOne({ code: 'SUPER_ADMIN' });

db.users.insertOne({
  username: 'admin',
  email: 'admin@topwiki.com',
  // BCrypt hash for "admin123"
  passwordHash: '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
  nickname: 'Super Admin',
  avatar: '',
  phone: '',
  status: 'ACTIVE',
  roleIds: [superAdminRole._id],
  lastLoginAt: null,
  lastLoginIp: null,
  loginFailCount: 0,
  createdAt: new Date(),
  updatedAt: new Date()
});

print('TopWiki IAM database initialized successfully');
print('Default admin user: admin / admin123');
