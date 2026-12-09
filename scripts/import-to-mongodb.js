// One-shot Oracle CSV export -> MongoDB Atlas importer & counter seeder
// Usage:
//   EXPORT_DIR=./oracle-export mongosh "$MONGODB_URI" --file scripts/import-to-mongodb.js

const fs = require("fs");
const path = require("path");

const dbName = process.env.MONGODB_DATABASE || "resolveflow";
const exportDir = process.env.EXPORT_DIR || "./oracle-export";
const targetDb = db.getSiblingDB(dbName);

function parseCsvLine(line) {
  const fields = [];
  let current = "";
  let inQuotes = false;

  for (let i = 0; i < line.length; i++) {
    const ch = line[i];
    if (inQuotes) {
      if (ch === '"' && line[i + 1] === '"') {
        current += '"';
        i++;
      } else if (ch === '"') {
        inQuotes = false;
      } else {
        current += ch;
      }
    } else if (ch === '"') {
      inQuotes = true;
    } else if (ch === ",") {
      fields.push(current);
      current = "";
    } else {
      current += ch;
    }
  }
  fields.push(current);
  return fields;
}

function readCsv(filePath) {
  if (!fs.existsSync(filePath)) {
    print(`Skipping missing file: ${filePath}`);
    return [];
  }
  const lines = fs
    .readFileSync(filePath, "utf8")
    .split(/\r?\n/)
    .filter((l) => l.trim().length > 0);
  if (lines.length < 2) {
    return [];
  }
  const headers = parseCsvLine(lines[0]).map((h) => h.trim().toUpperCase());
  return lines.slice(1).map((line) => {
    const values = parseCsvLine(line);
    const row = {};
    headers.forEach((h, idx) => {
      row[h] = values[idx] !== undefined ? values[idx].trim() : "";
    });
    return row;
  });
}

function toInt(val) {
  const n = parseInt(val, 10);
  return Number.isNaN(n) ? null : n;
}

function toDate(val) {
  if (!val) {
    return new Date();
  }
  const parsed = new Date(val);
  return Number.isNaN(parsed.getTime()) ? new Date() : parsed;
}

function maxId(collectionName, idField) {
  const top = targetDb
    .getCollection(collectionName)
    .find({}, { [idField]: 1 })
    .sort({ [idField]: -1 })
    .limit(1)
    .toArray();
  return top.length > 0 && typeof top[0][idField] === "number" ? top[0][idField] : 0;
}

// 1. Import USERS
const userRows = readCsv(path.join(exportDir, "users.csv"));
userRows.forEach((r) => {
  const userId = toInt(r.USER_ID);
  if (userId === null) return;
  targetDb.users.replaceOne(
    { userId },
    {
      userId,
      name: r.NAME,
      email: r.EMAIL,
      passwordHash: r.PASSWORD_HASH,
      role: r.ROLE,
    },
    { upsert: true }
  );
});
print(`Imported ${userRows.length} user(s).`);

// 2. Import TICKETS
const ticketRows = readCsv(path.join(exportDir, "tickets.csv"));
ticketRows.forEach((r) => {
  const ticketId = toInt(r.TICKET_ID);
  if (ticketId === null) return;
  targetDb.tickets.replaceOne(
    { ticketId },
    {
      ticketId,
      title: r.TITLE,
      description: r.DESCRIPTION,
      priority: r.PRIORITY,
      status: r.STATUS || "OPEN",
      createdBy: toInt(r.CREATED_BY),
      assignedTo: toInt(r.ASSIGNED_TO),
      createdAt: toDate(r.CREATED_AT),
    },
    { upsert: true }
  );
});
print(`Imported ${ticketRows.length} ticket(s).`);

// 3. Import TICKET_COMMENTS
const commentRows = readCsv(path.join(exportDir, "ticket_comments.csv"));
commentRows.forEach((r) => {
  const commentId = toInt(r.COMMENT_ID);
  if (commentId === null) return;
  targetDb.ticket_comments.replaceOne(
    { commentId },
    {
      commentId,
      ticketId: toInt(r.TICKET_ID),
      userId: toInt(r.USER_ID),
      commentText: r.COMMENT_TEXT,
      commentedAt: toDate(r.COMMENTED_AT),
    },
    { upsert: true }
  );
});
print(`Imported ${commentRows.length} comment(s).`);

// 4. Create indexes
targetDb.users.createIndex({ email: 1 }, { unique: true });
targetDb.users.createIndex({ userId: 1 }, { unique: true });
targetDb.tickets.createIndex({ ticketId: 1 }, { unique: true });
targetDb.tickets.createIndex({ createdBy: 1 });
targetDb.tickets.createIndex({ assignedTo: 1 });
targetDb.ticket_comments.createIndex({ commentId: 1 }, { unique: true });
targetDb.ticket_comments.createIndex({ ticketId: 1, commentedAt: 1 });

// 5. Seed counters with max IDs
const sequences = [
  { _id: "users", seq: maxId("users", "userId") },
  { _id: "tickets", seq: maxId("tickets", "ticketId") },
  { _id: "ticket_comments", seq: maxId("ticket_comments", "commentId") },
];
sequences.forEach((s) => {
  targetDb.counters.replaceOne({ _id: s._id }, s, { upsert: true });
});

print("Seeded counters:", JSON.stringify(sequences));
