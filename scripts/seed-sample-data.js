// Bootstrap sample users, tickets, comments, and counters in MongoDB
// Usage:
//   mongosh "$MONGODB_URI" --file scripts/seed-sample-data.js

const dbName = process.env.MONGODB_DATABASE || "resolveflow";
const targetDb = db.getSiblingDB(dbName);

targetDb.users.deleteMany({});
targetDb.tickets.deleteMany({});
targetDb.ticket_comments.deleteMany({});
targetDb.counters.deleteMany({});

targetDb.users.insertMany([
  {
    userId: 1,
    name: "Alice Employee",
    email: "alice@resolveflow.io",
    passwordHash: "emp123",
    role: "EMPLOYEE",
  },
  {
    userId: 2,
    name: "Bob Technician",
    email: "bob@resolveflow.io",
    passwordHash: "tech123",
    role: "TECHNICIAN",
  },
  {
    userId: 3,
    name: "Carol Technician",
    email: "carol@resolveflow.io",
    passwordHash: "tech456",
    role: "TECHNICIAN",
  },
]);

targetDb.tickets.insertMany([
  {
    ticketId: 1,
    title: "Email client sync delay",
    description: "Inbox takes 15 minutes to receive new messages.",
    priority: "LOW",
    status: "OPEN",
    createdBy: 1,
    assignedTo: null,
    createdAt: new Date(Date.now() - 3600 * 1000 * 4),
  },
  {
    ticketId: 2,
    title: "Printer jam on 3rd floor",
    description: "Shared laser printer shows paper tray sensor error.",
    priority: "MEDIUM",
    status: "IN_PROGRESS",
    createdBy: 1,
    assignedTo: 2,
    createdAt: new Date(Date.now() - 3600 * 1000 * 2),
  },
]);

targetDb.ticket_comments.insertMany([
  {
    commentId: 1,
    ticketId: 2,
    userId: 2,
    commentText: "Ordered replacement roller kit; inspecting tray sensor.",
    commentedAt: new Date(Date.now() - 3600 * 1000),
  },
]);

targetDb.counters.insertMany([
  { _id: "users", seq: 3 },
  { _id: "tickets", seq: 2 },
  { _id: "ticket_comments", seq: 1 },
]);

targetDb.users.createIndex({ email: 1 }, { unique: true });
targetDb.users.createIndex({ userId: 1 }, { unique: true });
targetDb.tickets.createIndex({ ticketId: 1 }, { unique: true });
targetDb.tickets.createIndex({ createdBy: 1 });
targetDb.tickets.createIndex({ assignedTo: 1 });
targetDb.ticket_comments.createIndex({ commentId: 1 }, { unique: true });
targetDb.ticket_comments.createIndex({ ticketId: 1, commentedAt: 1 });

print("Seeded resolveflow database successfully.");
