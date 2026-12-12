import { spawn } from 'node:child_process';
import { readFileSync } from 'node:fs';
import path from 'node:path';
import net from 'node:net';

const { scenario, command, camera, screenshot, mct } = await import(process.env.HARNESS_E2E_LIB);

const sleep = milliseconds => new Promise(resolve => setTimeout(resolve, milliseconds));
const serverDir = process.env.HARNESS_SERVER_DIR ?? path.resolve(process.cwd(), '../../server');
const serverStateFile = path.join(path.dirname(serverDir), 'server.json');
const serverProperties = readFileSync(path.join(serverDir, 'server.properties'), 'utf8');
const serverHost = serverProperties.match(/^server-ip=(.+)$/m)?.[1] ?? '127.0.0.1';
const serverPort = Number(serverProperties.match(/^server-port=(\d+)$/m)?.[1] ?? 25565);
const serverAddress = `${serverHost}:${serverPort}`;
const serverScript = process.platform === 'win32' ? 'run.bat' : './run.sh';

function portReachable() {
  return new Promise(resolve => {
    const socket = net.connect({ host: serverHost, port: serverPort });
    const finish = value => {
      socket.destroy();
      resolve(value);
    };
    socket.setTimeout(500);
    socket.once('connect', () => finish(true));
    socket.once('timeout', () => finish(false));
    socket.once('error', () => finish(false));
  });
}

async function waitForPort(open, timeoutMs) {
  const deadline = Date.now() + timeoutMs;
  while (Date.now() < deadline) {
    if (await portReachable() === open) {
      return;
    }
    await sleep(500);
  }
  throw new Error(`Server ${serverAddress} did not ${open ? 'open' : 'close'}`);
}

async function reconnect(client) {
  for (let attempt = 0; attempt < 5; attempt++) {
    try {
      await mct(client, 'client', 'reconnect', '--address', serverAddress);
      break;
    } catch {
      await sleep(2000);
    }
  }
  await sleep(5000);
  // A command only runs once the client has joined the world, so it doubles
  // as the readiness check after the reconnect request.
  for (let attempt = 0; attempt < 60; attempt++) {
    try {
      await command(client, 'gamemode spectator');
      return;
    } catch {
      await sleep(2000);
    }
  }
  throw new Error(`Client did not reconnect to ${serverAddress}`);
}

async function restartServer(client) {
  try {
    await command(client, 'save-all flush');
  } catch {
    // A disconnect here is handled by the stop step below.
  }
  try {
    await command(client, 'stop');
  } catch {
    // The stop command closes the connection before a reply arrives.
  }
  if (await portReachable()) {
    try {
      const { pid } = JSON.parse(readFileSync(serverStateFile, 'utf8'));
      if (pid) {
        process.kill(pid, 'SIGTERM');
      }
    } catch {
      // Fall through to the port wait and report the timeout there.
    }
  }
  await waitForPort(false, 60000);
  const server = spawn(serverScript, ['--nogui'], { cwd: serverDir, stdio: 'ignore', detached: true });
  server.unref();
  await waitForPort(true, 180000);
  await sleep(5000);
  return server;
}

function stopServer(server) {
  try {
    process.kill(-server.pid, 'SIGTERM');
  } catch {
    // The restarted server has already exited.
  }
}

const dependencySamples = [
  'tfc:rock/raw/granite',
  'naturesaura:gold_fiber',
  'patchouli:guide_book',
  'tfaura:wood/lumber/ancient',
  'tfaura:metal/ingot/infused_iron',
  'naturesaura:aura_detector',
  'tfaura:wood/log/ancient',
];

const progressionSamples = [
  'naturesaura:gold_leaf',
  'naturesaura:gold_powder',
  'naturesaura:gold_brick',
  'tfaura:wood/sapling/ancient',
  'tfaura:wood/lumber/ancient',
  'naturesaura:nature_altar',
  'tfaura:metal/ingot/infused_iron',
  'tfaura:metal/ingot/tainted_gold',
  'naturesaura:infused_iron_pickaxe',
  'naturesaura:infused_iron_helmet',
  'naturesaura:flower_generator',
  'naturesaura:moss_generator',
  'naturesaura:projectile_generator',
];

const persistedSamples = [
  'tfaura:metal/ingot/infused_iron',
  'tfaura:metal/ingot/tainted_gold',
  'tfaura:wood/lumber/ancient',
  'naturesaura:gold_powder',
];

async function frames(client, items, wallZ, width) {
  for (let i = 0; i < items.length; i++) {
    const x = (i % width - (width - 1) / 2) * 2;
    const y = 202 + Math.floor(i / width) * 2;
    await command(client,
      `summon minecraft:item_frame ${x} ${y} ${wallZ + 1} {Facing:3b,Fixed:1b,ItemRotation:0b,Item:{id:"${items[i]}",count:1}}`);
  }
}

await scenario(async ({ clients }) => {
  const client = clients[0];

  // Spectator keeps the camera still and hides the hotbar and hand so every
  // scene is judged only by the placed content and item sprites.
  await command(client, 'gamemode spectator');
  await new Promise(resolve => setTimeout(resolve, 1000));
  await command(client, 'gamerule doDaylightCycle false');
  await command(client, 'gamerule doWeatherCycle false');
  await command(client, 'gamerule randomTickSpeed 0');
  await command(client, 'gamerule spawnChunkRadius 0');

  // AC-F018-001: all required dependencies contribute content, then the data
  // pack is reloaded while the client stays connected.
  await camera(client, { x: 0.5, y: 201.6, z: 6.0, yaw: 180, pitch: 4 });
  await command(client, 'fill -8 199 -4 8 199 6 minecraft:stone');
  await command(client, 'fill -8 200 -4 8 205 -4 minecraft:stone');
  await frames(client, dependencySamples, -4, dependencySamples.length);
  await command(client, 'reload');
  await new Promise(resolve => setTimeout(resolve, 3000));
  screenshot(client, 'AC-F018-001', 'dependencies-after-reload');

  // AC-F018-002: outputs of the in-scope chain from Golden Leaves through the
  // altar metals, infused equipment and aura devices.
  await camera(client, { x: 0.5, y: 201.6, z: 31.0, yaw: 180, pitch: 4 });
  await command(client, 'fill -8 199 19 8 199 31 minecraft:stone');
  await command(client, 'fill -8 200 21 8 207 21 minecraft:stone');
  await frames(client, progressionSamples, 21, 7);
  await command(client, 'setblock -6 200 27 minecraft:grass_block');
  await command(client, 'setblock -6 201 27 tfaura:wood/sapling/ancient');
  await command(client, 'setblock -3 200 27 tfaura:wood/leaves/golden[stage=3,persistent=true]');
  await command(client, 'setblock 0 200 27 tfaura:wood/log/ancient[axis=y]');
  await command(client, 'setblock 3 200 27 minecraft:dirt');
  await command(client, 'setblock 3 201 27 tfaura:plant/aura_bloom');
  await new Promise(resolve => setTimeout(resolve, 3000));
  screenshot(client, 'AC-F018-002', 'integration-outputs');

  // AC-F018-003: a processed and an unprocessed aura plant, partially charged
  // Ancient Leaves, a growing sapling, a TFC wheat crop, and processed
  // materials are displayed after a data reload, a forced chunk unload/reload,
  // a server stop/start and a client reconnect.
  await camera(client, { x: 0.5, y: 201.6, z: 52.0, yaw: 180, pitch: 4 });
  await command(client, 'fill -8 199 40 8 199 52 minecraft:stone');
  await command(client, 'fill -8 200 42 8 205 42 minecraft:stone');
  await frames(client, persistedSamples, 42, persistedSamples.length);
  await command(client, 'setblock -6 200 47 minecraft:dirt');
  await command(client, 'setblock -6 201 47 tfaura:plant/aura_bloom');
  await command(client, 'data merge block -6 201 47 {natural:1b,supplied:1b}');
  await command(client, 'setblock -4 200 47 minecraft:dirt');
  await command(client, 'setblock -4 201 47 tfaura:plant/aura_bloom');
  await command(client, 'data merge block -4 201 47 {natural:1b,supplied:0b}');
  await command(client, 'setblock -2 200 47 minecraft:grass_block');
  await command(client, 'setblock -2 201 47 tfaura:wood/sapling/ancient');
  await command(client, 'setblock 0 200 47 tfc:farmland/entisol');
  await command(client, 'setblock 0 201 47 tfc:crop/wheat[age=3]');
  await command(client, 'setblock 2 200 47 tfaura:wood/log/ancient[axis=y]');
  await command(client, 'setblock 2 201 47 tfaura:wood/leaves/ancient[persistent=true]');
  await command(client, 'data merge block 2 201 47 {aura:1000}');
  await command(client, 'setblock 4 200 47 tfaura:wood/leaves/golden[stage=2,persistent=true]');
  await command(client, 'setblock 6 200 47 tfaura:wood/leaves/decayed[persistent=true]');
  await command(client, 'reload');
  await sleep(3000);

  // Force the scene chunks to unload while the player is far away, then load
  // them back from the saved world.
  await command(client, 'forceload add -6 42 6 47');
  await command(client, 'tp @s 10000 201 10000');
  await sleep(2000);
  await command(client, 'forceload remove -6 42 6 47');
  await sleep(3000);
  await camera(client, { x: 0.5, y: 201.6, z: 52.0, yaw: 180, pitch: 4 });
  await sleep(2000);

  const restartedServer = await restartServer(client);
  try {
    await reconnect(client);
    await command(client, 'reload');
    await camera(client, { x: 0.5, y: 201.6, z: 52.0, yaw: 180, pitch: 4 });
    await sleep(10000);
    screenshot(client, 'AC-F018-003', 'persisted-state-after-restart');
    await sleep(2000);
  } finally {
    stopServer(restartedServer);
  }
});
