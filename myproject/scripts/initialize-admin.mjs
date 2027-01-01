import { createHash } from 'node:crypto';
import { spawnSync } from 'node:child_process';

const database = process.env.DB_NAME || 'attendance';
const password = process.env.ADMIN_INITIAL_PASSWORD;
if (!password || password.length < 8 || password.length > 128) {
    throw new Error('Set ADMIN_INITIAL_PASSWORD to an 8-128 character password.');
}
function sql(query) {
    const result = spawnSync(process.env.MYSQL_BIN || 'mysql', [
        '-h', process.env.DB_HOST || '127.0.0.1', '-u', process.env.DB_USER || 'root',
        '-D', database, '--default-character-set=utf8mb4', '--batch', '--skip-column-names',
    ], { input: query, encoding: 'utf8', windowsHide: true });
    if (result.error || result.status !== 0) throw new Error(result.error?.message || result.stderr);
    return result.stdout.trim();
}
const columnCount = sql("SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='user' AND column_name='account_enabled';");
if (columnCount === '0') sql('ALTER TABLE `user` ADD COLUMN `account_enabled` tinyint(1) NOT NULL DEFAULT 1;');
const existing = sql("SELECT backendrole FROM `user` WHERE username='admin';");
if (existing) {
    if (existing !== 'ADMIN') throw new Error('The username admin already belongs to another role; no account was changed.');
    console.log('Admin already exists; existing password preserved.');
} else {
    const md5 = value => createHash('md5').update(value).digest('hex');
    const hash = createHash('sha256').update(`springbootStudy${md5(md5(password))}springbootStudy`).digest('hex');
    sql(`INSERT INTO user (username,password,role,backendrole,name,employeestatus,account_enabled) VALUES ('admin','${hash}',10,'ADMIN','系统管理员','在职',1);`);
    console.log('Created admin. Existing user accounts and passwords preserved.');
}
