# FSFF Version 1 Specification
FSFF (Frankie's Save File Format) is a big-endian binary file format built to handle the storage of user data. At it's core, FSFF Files are collections of
**entries** which contain elements of data.

## Table of Contents
<!-- TOC -->
* [FSFF Version 1 Specification](#fsff-version-1-specification)
  * [Table of Contents](#table-of-contents)
  * [Example Structure](#example-structure)
  * [Sections of a FSFF File](#sections-of-a-fsff-file)
  * [Types](#types)
  * [Bytecode](#bytecode)
    * [Credit](#credit)
<!-- TOC -->

## Example Structure
```
FSFF001 // Magic Number
00 02 // 16-bit integer representing length of entry table
/* Start of Entry Table */
/** Start of Entry Description 0 **/
47 61 6D 65 2E 43 75 72 72 65 6E 74 4C 65 76 65 6C 00 // Null-terminated String: "Game.CurrentLevel" + NUL
02 // Type, uint8
00 01 // 16-bit integer of elements in data
/** End of Entry Description 0 **/
/** Start of Entry Description 1 **/
50 6C 61 79 65 72 2E 50 6F 69 6E 74 73 45 61 72 6E 65 64 00 // Null-terminated String "Players.PointsEarned" + NUL
06 // Type, uint32
00 01 // 16-bit integer of elements in data
/** End of Entry Description 1 **/
/* End of Entry Table */
// Begin data for next entry (0)
/** UINT8 DATA HERE **/
AF // End data for entry (0)
// Begin data for next entry (1)
/** UINT32 DATA HETE **/
AF // Finish data for entry (1)
/* END OF FILE **/
```
## Sections of a FSFF File
- Magic Number
  - This is a constant value `FSFF001`, specifically this is the signature for FSFF Version 1 compliant files
  - In Hexadecimal this will be encoded as such (ASCII Encoding): `46 53 46 46 30 30 31`
- Entry Table Length
  - 16-bit unsigned integer representing the number of entries in the Entry Table
- Entry Table
  - A collection of **Entry Descriptions**
    - An entry description contains three fields
      - Name - Null-Terminated String
      - Data Type - 8-bit unsigned integer
      - Number of elements - 16-bit unsigned integer
- Entries
  - Each entry ends with `AF`.
  - The length of each element in the entry is determined by it's type.
  - FSFF Implementations should not soley rely on the `AF` marker, The use of the `AF` marker should only be used as verification.
  - The full length of each entry should be first determined by the size of each element times the amount of elements.
- EOF
  - EOF can either be determined by reaching the end of the file or the `FSFFEOF` marker, or in hexadecimal (ASCII Encoding): `46 53 46 46 45 4F 46`
  - the `FSFFEOF` marker should only be used in times of an abrupt ending of the file. Otherwise simply end the file.
  - Implements should log an unexpected EOF warning/error when the `FSFFEOF` marker is present, but still gracefully shutdown

## Types

| Type     | Bytecode | Size in Bytes                        | Notes                     |
|----------|----------|--------------------------------------|---------------------------|
| `int8`   | `01`     | 1                                    |                           |
| `uint8`  | `02`     | 1                                    |                           |
| `int16`  | `03`     | 2                                    |                           |
| `uint16` | `04`     | 2                                    |                           |
| `int32`  | `05`     | 4                                    |                           |
| `uint32` | `06`     | 4                                    |                           |
| `int64`  | `07`     | 8                                    |                           |
| `uint64` | `08`     | 8                                    |                           |
| `string` | `09`     | 1 per character (including NUL byte) | Null-terminated           |
| `float`  | `0A`     | 4                                    | IEEE 754 Single-Precision |
| `double` | `0B`     | 8                                    | IEEE 754 Double-Precision |

## Bytecode

| Bytecode               | Description        |
|------------------------|--------------------|
| `01`-`0B`              | Types              |
| `46 53 46 46 30 30 31` | File Signature     |
| `46 53 46 46 45 4F 46` | End of File Marker |
| `AF`                   | End Entry Data     |

### Credit
Authored by Frankie A