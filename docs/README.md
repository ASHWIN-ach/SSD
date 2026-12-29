# Morse Code Utility

## Roles
| Role | Files | Still to do yourself |
|---|---|---|
| Team manager / architect | Command, Translator, this document | Check UML, record code review, run UAT |
| Server programmer | MorseServer, MorseCodec | Review and explain state, errors, maps |
| Client programmer | MorseClient, MorseDriver | Configurable host and port |
| Test engineer | MorseServerTest | Add tests, e.g. two clients, punctuation |

## Protocol (C = client, S = server)
| Request | Messages |
|---|---|
| ENCODE / DECODE | C: enum, C: string, S: string or error |
| HISTORY | C: enum, S: int n, S: n strings |

A wrong message type is rejected and the server waits for a new command. Closing the connection ends the session.
Format: letters separated by spaces, words by ` / `. Input limit: 2000 characters. History: last 5 per connection.

## Class model
```mermaid
classDiagram
  Application <|-- Server
  Application <|-- Client
  Server <|-- MorseServer
  Client <|-- MorseClient
  Translator <|.. MorseCodec
  MorseServer --> Translator
  MorseServer ..> Command
  MorseClient ..> Command
```

## User acceptance tests
| Step | Expected | Pass? |
|---|---|---|
| Encode `SOS` | `... --- ...` | |
| Decode `... --- ...` | `SOS` | |
| Encode `#` | Error shown, menu returns | |
| Encode a small text file | Morse shown | |
| History after the above | Successful translations listed | |

## Sources
| Title | Use |
|---|---|
| Claude (Anthropic AI) | Generated initial code, tests and documents |
